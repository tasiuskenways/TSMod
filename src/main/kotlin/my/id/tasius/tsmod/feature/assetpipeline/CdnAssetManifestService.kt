package my.id.tasius.tsmod.feature.assetpipeline

import com.google.gson.Gson
import kotlinx.coroutines.withContext
import my.id.tasius.tsmod.config.AssetPipelineConfig
import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.core.dispatcher.DispatcherProvider
import my.id.tasius.tsmod.core.logging.Logger
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.TimeUnit

class CdnAssetManifestService(
    config: ModConfigBundle,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger
) : AssetManifestService {
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .callTimeout(config.assetPipeline.requestTimeoutMillis, TimeUnit.MILLISECONDS)
        .build()

    @Volatile
    private var activeConfig: AssetPipelineConfig = config.assetPipeline

    @Volatile
    private var cachedManifest: AssetManifest? = null

    @Volatile
    private var fetchedAtMillis: Long = 0L

    override fun updateConfig(config: AssetPipelineConfig) {
        this.activeConfig = config
        this.cachedManifest = null // Invalidate cache when config changes
        logger.info("Asset pipeline configuration updated from server. New manifest URL: ${config.manifestUrl}")
    }

    override suspend fun currentManifest(): AssetManifest? {
        val config = activeConfig
        if (!config.enabled || config.offlineMode) {
            return cachedManifest
        }
        val now = System.currentTimeMillis()
        val ttlMillis = config.manifestTtlSeconds * 1_000L
        cachedManifest?.let { manifest ->
            if (now - fetchedAtMillis < ttlMillis) {
                return manifest
            }
        }
        return refreshManifest() ?: cachedManifest
    }

    private suspend fun refreshManifest(): AssetManifest? = withContext(dispatchers.network) {
        val config = activeConfig
        val manifestUrl = config.manifestUrl
        if (!isAllowedUrl(manifestUrl)) {
            logger.warn("Rejected manifest URL because host is not whitelisted: $manifestUrl")
            return@withContext null
        }

        runCatching {
            val request = Request.Builder().url(manifestUrl).method("GET", null).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Manifest request failed with HTTP ${response.code}")
                }
                val body = response.body?.string() ?: error("Manifest response body was empty")
                val manifest = gson.fromJson(body, AssetManifest::class.java)
                
                val resolvedBaseUrl = try {
                    val uri = URI(manifest.baseUrl)
                    if (uri.isAbsolute) {
                        manifest.baseUrl
                    } else {
                        URI(manifestUrl).resolve(uri).toString()
                    }
                } catch (_: Exception) {
                    error("Invalid baseUrl in manifest: ${manifest.baseUrl}")
                }

                if (!isAllowedUrl(resolvedBaseUrl)) {
                    error("Manifest resolved baseUrl is not whitelisted: $resolvedBaseUrl")
                }
                
                val finalManifest = manifest.copy(baseUrl = resolvedBaseUrl)
                cachedManifest = finalManifest
                fetchedAtMillis = System.currentTimeMillis()
                logger.info("Loaded asset manifest ${finalManifest.version} with ${finalManifest.assets.size} assets from $manifestUrl")
                finalManifest
            }
        }.getOrElse {
            logger.warn("Unable to refresh asset manifest from $manifestUrl; keeping last known version. Error: ${it.message}")
            null
        }
    }

    private fun isAllowedUrl(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        if (!uri.isAbsolute) return true // Relative URLs are trusted if the manifest itself was trusted
        
        if (uri.scheme != "https") {
            return false
        }
        return uri.host in activeConfig.allowedHosts
    }
}
