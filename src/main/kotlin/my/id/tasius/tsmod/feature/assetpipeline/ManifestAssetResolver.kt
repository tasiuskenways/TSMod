package my.id.tasius.tsmod.feature.assetpipeline

import net.minecraft.util.Identifier

class ManifestAssetResolver(
    private val manifestService: AssetManifestService
) : AssetResolver {
    override suspend fun resolve(key: String, fallback: Identifier): AssetResolution {
        if (key.startsWith("http")) {
            // Direct URL support: Create a virtual entry
            return AssetResolution(
                key = key,
                fallback = fallback,
                baseUrl = null,
                entry = AssetEntry(
                    path = key,
                    hash = key, // Use URL as hash for absolute assets
                    version = "remote"
                )
            )
        }
        val manifest = manifestService.currentManifest()
        return AssetResolution(key, fallback, manifest?.baseUrl, manifest?.assets?.get(key))
    }
}
