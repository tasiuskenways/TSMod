package my.id.tasius.tsmod.feature.assetpipeline

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.withContext
import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.core.dispatcher.DispatcherProvider
import my.id.tasius.tsmod.core.logging.Logger
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists

class DiskAndMemoryCacheManager(
    private val config: ModConfigBundle,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger
) : CacheManager {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val cacheDir: Path = FabricLoader.getInstance().gameDir.resolve("cache/tsmod/assets")

    override suspend fun read(hash: String): ByteArray? = withContext(dispatchers.io) {
        val safeHash = sanitize(hash)
        val dataPath = cacheDir.resolve("$safeHash.png")
        val metadataPath = cacheDir.resolve("$safeHash.json")
        if (!dataPath.exists() || !metadataPath.exists()) {
            return@withContext null
        }

        val metadata = runCatching {
            Files.newBufferedReader(metadataPath).use { gson.fromJson(it, CacheMetadata::class.java) }
        }.getOrElse {
            logger.warn("Corrupt metadata for $safeHash, invalidating cache entry", it)
            invalidate(hash)
            return@withContext null
        }

        val now = System.currentTimeMillis()
        val ttlMillis = config.assetPipeline.diskTtlSeconds * 1_000L
        if (ttlMillis > 0 && now - metadata.timestampMillis > ttlMillis) {
            invalidate(hash)
            return@withContext null
        }

        runCatching { Files.readAllBytes(dataPath) }.getOrElse {
            logger.warn("Unable to read cached asset $safeHash, invalidating", it)
            invalidate(hash)
            null
        }
    }

    override suspend fun write(hash: String, version: String, bytes: ByteArray) = withContext(dispatchers.io) {
        val safeHash = sanitize(hash)
        cacheDir.createDirectories()
        Files.write(cacheDir.resolve("$safeHash.png"), bytes)
        Files.newBufferedWriter(cacheDir.resolve("$safeHash.json")).use { writer ->
            gson.toJson(CacheMetadata(safeHash, version, System.currentTimeMillis()), writer)
        }
    }

    override suspend fun invalidate(hash: String) = withContext(dispatchers.io) {
        val safeHash = sanitize(hash)
        cacheDir.resolve("$safeHash.png").deleteIfExists()
        cacheDir.resolve("$safeHash.json").deleteIfExists()
        Unit
    }

    private fun sanitize(hash: String): String {
        return hash.removePrefix("sha256-").filter { it.isLetterOrDigit() }
    }
}

private data class CacheMetadata(
    val hash: String,
    val version: String,
    val timestampMillis: Long
)
