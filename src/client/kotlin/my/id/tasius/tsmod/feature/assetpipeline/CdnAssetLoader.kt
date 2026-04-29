package my.id.tasius.tsmod.feature.assetpipeline

import kotlinx.coroutines.*
import my.id.tasius.tsmod.config.AssetPipelineConfig
import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.core.dispatcher.DispatcherProvider
import my.id.tasius.tsmod.core.logging.Logger
import my.id.tasius.tsmod.utils.modId
import net.minecraft.client.MinecraftClient
import net.minecraft.client.texture.NativeImage
import net.minecraft.client.texture.NativeImageBackedTexture
import net.minecraft.util.Identifier
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class CdnAssetLoader(
    config: ModConfigBundle,
    private val resolver: AssetResolver,
    private val cacheManager: CacheManager,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger
) : AssetLoader {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val inFlight = ConcurrentHashMap<String, Deferred<AssetLoadResult>>()
    private val requested = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var activeConfig: AssetPipelineConfig = config.assetPipeline

    private val textures = SynchronizedLruCache<String, Identifier>(activeConfig.memoryEntries) { id ->
        // Delay destruction slightly to ensure any current render frames are finished
        MinecraftClient.getInstance().execute {
            logger.debug("Evicting and destroying CDN texture $id")
            MinecraftClient.getInstance().textureManager.destroyTexture(id)
        }
    }

    private var client = OkHttpClient.Builder()
        .callTimeout(activeConfig.requestTimeoutMillis, TimeUnit.MILLISECONDS)
        .build()

    override fun updateConfig(config: AssetPipelineConfig) {
        val oldManifestUrl = activeConfig.manifestUrl
        this.activeConfig = config
        this.client = OkHttpClient.Builder()
            .callTimeout(config.requestTimeoutMillis, TimeUnit.MILLISECONDS)
            .build()
        
        // If manifest URL changed, clear everything to be safe
        if (oldManifestUrl != config.manifestUrl) {
            clearCache()
        }
        
        logger.info("Asset loader configuration updated from server.")
    }

    override fun clearCache() {
        requested.clear()
        textures.clear() // This triggers onEvict for all entries
        logger.info("CDN asset cache cleared and textures destroyed.")
    }

    override fun currentTexture(key: String, fallback: Identifier): Identifier {
        return textures.get(key) ?: fallback
    }

    override fun requestTexture(key: String, fallback: Identifier) {
        if (!requested.add(key) || textures.get(key) != null) {
            return
        }
        scope.launch {
            val result = loadTexture(key, fallback)
            if (result is AssetLoadResult.Fallback) {
                requested.remove(key)
            }
        }
    }

    override suspend fun loadTexture(key: String, fallback: Identifier): AssetLoadResult {
        textures.get(key)?.let { return AssetLoadResult.Ready(it) }
        val deferred = inFlight.computeIfAbsent(key) {
            scope.async {
                runCatching { loadTextureInternal(key, fallback) }.getOrElse {
                    logger.warn("Asset $key failed to load; using fallback", it)
                    AssetLoadResult.Fallback(fallback, it.message ?: "load failed")
                }
            }
        }
        return try {
            deferred.await()
        } finally {
            inFlight.remove(key, deferred)
        }
    }

    private suspend fun loadTextureInternal(key: String, fallback: Identifier): AssetLoadResult {
        val config = activeConfig
        if (!config.enabled) {
            return AssetLoadResult.Fallback(fallback, "asset pipeline disabled")
        }
        val resolution = resolver.resolve(key, fallback)
        val entry = resolution.entry ?: return AssetLoadResult.Fallback(fallback, "manifest asset missing")
        val hash = entry.normalizedHash

        val cachedBytes = cacheManager.read(hash)
        val bytes = if (cachedBytes != null && validateBytes(cachedBytes, entry)) {
            cachedBytes
        } else {
            if (cachedBytes != null) {
                cacheManager.invalidate(hash)
            }
            if (config.offlineMode) {
                return AssetLoadResult.Fallback(fallback, "offline and cache miss")
            }
            // resolution.baseUrl can be null for direct URLs
            val downloaded = download(resolution.baseUrl, entry)
                ?: return AssetLoadResult.Fallback(fallback, "download rejected")
            cacheManager.write(hash, entry.version, downloaded)
            downloaded
        }

        val identifier = uploadTexture(key, hash, bytes)
        textures.put(key, identifier)
        return AssetLoadResult.Ready(identifier)
    }

    private suspend fun download(baseUrl: String?, entry: AssetEntry): ByteArray? = withContext(dispatchers.network) {
        val config = activeConfig
        val url = runCatching {
            if (baseUrl == null) entry.path else URI(baseUrl).resolve(entry.path).toString()
        }.getOrNull() ?: return@withContext null
        
        if (!isAllowedUrl(url)) {
            logger.warn("Rejected asset download from $url because host is not in allowedHosts: ${config.allowedHosts}")
            return@withContext null
        }
        runCatching {
            logger.debug("Downloading asset from $url")
            val request = Request.Builder().url(url).method("GET", null).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Asset request failed with HTTP ${response.code} for $url")
                }
                val body = response.body ?: error("Asset response body was empty for $url")
                val declaredSize = body.contentLength()
                if (declaredSize > activeConfig.maxFileBytes) {
                    error("Asset exceeds max size: $declaredSize (max: ${activeConfig.maxFileBytes})")
                }
                val bytes = body.byteStream().use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) {
                            break
                        }
                        total += read
                        if (total > activeConfig.maxFileBytes) {
                            error("Asset exceeds max size during stream: $total")
                        }
                        output.write(buffer, 0, read)
                    }
                    output.toByteArray()
                }
                if (!validateBytes(bytes, entry)) {
                    error("Asset validation failed for ${entry.path} (hash mismatch or invalid format)")
                }
                logger.info("Successfully downloaded and validated asset: ${entry.path}")
                bytes
            }
        }.getOrElse {
            logger.error("Failed to download asset ${entry.path} from $url", it)
            null
        }
    }

    private suspend fun uploadTexture(key: String, hash: String, bytes: ByteArray): Identifier {
        val identifier = modId("cdn/${hash.take(16)}")
        
        // Check if already registered on main thread before doing expensive work
        val isRegistered = withContext(dispatchers.main) {
            MinecraftClient.getInstance().textureManager.getOrDefault(identifier, null) != null
        }
        
        if (isRegistered) {
            logger.debug("Reusing already registered texture for $identifier")
            return identifier
        }

        val image = withContext(dispatchers.decode) {
            runCatching { NativeImage.read(ByteArrayInputStream(bytes)) }.getOrNull()
                ?: error("Failed to decode image data for $key. Ensure it is a valid PNG, JPG, or BMP.")
        }
        
        return withContext(dispatchers.main) {
            dispatchers.requireMainThread("Texture upload")
            
            // Re-check in case it was registered while decoding
            val existing = MinecraftClient.getInstance().textureManager.getOrDefault(identifier, null)
            if (existing != null) {
                image.close() // Close the image since we aren't using it
                return@withContext identifier
            }

            val tex = NativeImageBackedTexture(image)
            MinecraftClient.getInstance().textureManager.registerTexture(identifier, tex)
            
            // Explicitly upload to GPU
            val uploadResult = runCatching { tex.upload() }
            if (uploadResult.isFailure) {
                logger.error("Failed to upload texture $identifier to GPU", uploadResult.exceptionOrNull())
            } else {
                logger.debug("Registered and uploaded CDN texture $identifier (GL ID: ${tex.glId})")
            }
            
            identifier
        }
    }

    private fun validateBytes(bytes: ByteArray, entry: AssetEntry): Boolean {
        if (bytes.size.toLong() > activeConfig.maxFileBytes) {
            logger.warn("Asset ${entry.path} validation failed: size ${bytes.size} exceeds limit")
            return false
        }
        entry.size?.let {
            if (bytes.size.toLong() != it) {
                logger.warn("Asset ${entry.path} validation failed: expected size $it, got ${bytes.size}")
                return false
            }
        }
        if (!isValidImage(bytes)) {
            logger.warn("Asset ${entry.path} validation failed: not a supported image format (PNG, JPG, BMP)")
            return false
        }
        if (entry.version == "remote") {
            return true // Skip hash validation for direct URLs
        }
        val actualHash = sha256(bytes)
        if (!actualHash.equals(entry.normalizedHash, ignoreCase = true)) {
            logger.warn("Asset ${entry.path} validation failed: hash mismatch. Expected ${entry.normalizedHash}, got $actualHash")
            return false
        }
        return true
    }

    private fun isValidImage(bytes: ByteArray): Boolean {
        if (bytes.size < 8) return false
        
        // PNG Header
        if (bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() && bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()) return true
        
        // JPEG Header
        if (bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()) return true
        
        // BMP Header
        if (bytes[0] == 0x42.toByte() && bytes[1] == 0x4D.toByte()) return true
        
        return false
    }

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    private fun isAllowedUrl(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        if (!uri.isAbsolute) return true
        
        if (uri.scheme != "https") {
            return false
        }
        return uri.host in activeConfig.allowedHosts
    }

    private fun safePath(value: String): String {
        return value.lowercase().map { char ->
            if (char.isLetterOrDigit() || char == '_' || char == '-' || char == '.') char else '_'
        }.joinToString("").replace(Regex("_+"), "_").trim('_').ifBlank { "asset" }
    }
}

private class SynchronizedLruCache<K, V>(
    private val maxEntries: Int,
    private val onEvict: (V) -> Unit = {}
) {
    private val values = object : LinkedHashMap<K, V>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean {
            val shouldRemove = size > maxEntries
            if (shouldRemove && eldest != null) {
                onEvict(eldest.value)
            }
            return shouldRemove
        }
    }

    @Synchronized
    fun get(key: K): V? = values[key]

    @Synchronized
    fun put(key: K, value: V) {
        values[key] = value
    }

    @Synchronized
    fun clear() {
        val iterator = values.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            onEvict(entry.value)
            iterator.remove()
        }
    }
}
