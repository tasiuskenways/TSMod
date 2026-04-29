package my.id.tasius.tsmod.feature.assetpipeline

import my.id.tasius.tsmod.config.AssetPipelineConfig
import net.minecraft.util.Identifier

data class AssetManifest(
    val version: String,
    val baseUrl: String,
    val assets: Map<String, AssetEntry>
)

data class AssetEntry(
    val path: String,
    val hash: String,
    val version: String,
    val size: Long? = null
) {
    val normalizedHash: String
        get() = hash.removePrefix("sha256-")
}

data class AssetResolution(
    val key: String,
    val fallback: Identifier,
    val baseUrl: String?,
    val entry: AssetEntry?
)

sealed class AssetLoadResult {
    data class Ready(val identifier: Identifier) : AssetLoadResult()
    data class Fallback(val identifier: Identifier, val reason: String) : AssetLoadResult()
}

interface AssetManifestService {
    suspend fun currentManifest(): AssetManifest?
    fun updateConfig(config: AssetPipelineConfig)
}

interface AssetResolver {
    suspend fun resolve(key: String, fallback: Identifier): AssetResolution
}

interface AssetLoader {
    fun currentTexture(key: String, fallback: Identifier): Identifier
    fun requestTexture(key: String, fallback: Identifier)
    suspend fun loadTexture(key: String, fallback: Identifier): AssetLoadResult
    fun updateConfig(config: AssetPipelineConfig)
    fun clearCache()
}

interface CacheManager {
    suspend fun read(hash: String): ByteArray?
    suspend fun write(hash: String, version: String, bytes: ByteArray)
    suspend fun invalidate(hash: String)
}
