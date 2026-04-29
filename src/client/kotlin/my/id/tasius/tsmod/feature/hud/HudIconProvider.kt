package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.core.logging.Logger
import my.id.tasius.tsmod.feature.assetpipeline.AssetLoader
import my.id.tasius.tsmod.utils.modId
import net.minecraft.util.Identifier

class HudIconProvider(
    private val assetLoader: AssetLoader,
    private val logger: Logger
) {
    fun textureFor(assetKey: String, fallbackPath: String): Identifier {
        val isFallbackUrl = fallbackPath.startsWith("http")
        val effectiveKey = if (assetKey.isBlank() && isFallbackUrl) fallbackPath else assetKey
        val fallback = if (isFallbackUrl) DEFAULT_ICON else (Identifier.tryParse(fallbackPath) ?: DEFAULT_ICON)
        
        if (effectiveKey.isBlank()) {
            return fallback
        }
        
        logger.debug("Requesting texture for key: $effectiveKey (fallback: $fallbackPath)")
        assetLoader.requestTexture(effectiveKey, fallback)
        val current = assetLoader.currentTexture(effectiveKey, fallback)
        if (current == fallback && !isFallbackUrl) {
             // If we have a fallback URL and the current is still default, try the URL immediately
             if (fallbackPath.startsWith("http")) {
                 assetLoader.requestTexture(fallbackPath, DEFAULT_ICON)
                 return assetLoader.currentTexture(fallbackPath, DEFAULT_ICON)
             }
        }
        return current
    }

    companion object {
        val DEFAULT_ICON: Identifier = modId("textures/gui/classes/default.png")
    }
}
