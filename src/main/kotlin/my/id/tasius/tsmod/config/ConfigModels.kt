package my.id.tasius.tsmod.config

import my.id.tasius.tsmod.core.model.ResourceType
import my.id.tasius.tsmod.core.model.Stats

data class ClassConfig(
    val id: String,
    val displayName: String = id.replaceFirstChar(Char::titlecase),
    val resourceType: ResourceType,
    val stats: Stats = Stats(),
    val icon: String = "minecraft:textures/item/bow.png",
    val assetKey: String = "class.$id.icon",
    val maxResource: Float = 100f,
    val regenerationPerTick: Float = 0.15f
)

data class RaceConfig(
    val id: String,
    val displayName: String = id.replaceFirstChar(Char::titlecase),
    val stats: Stats = Stats()
)

data class HudPositionConfig(
    val x: Int = 10,
    val y: Int = 10
)

data class BarTextureConfig(
    val health: String = "",
    val hunger: String = "",
    val resource: String = ""
)

data class UiConfig(
    val hud: HudPositionConfig = HudPositionConfig(),
    val textures: BarTextureConfig = BarTextureConfig(),
    val dragKeyTranslationKey: String = "key.tsmod.drag_hud"
)

data class LoggingConfig(
    val enabled: Boolean = true,
    val level: String = "INFO"
)

data class AssetPipelineConfig(
    val enabled: Boolean = true,
    val offlineMode: Boolean = false,
    val manifestUrl: String = "https://cdn.example.com/mod/manifest.json",
    val allowedHosts: List<String> = listOf("cdn.example.com"),
    val maxFileBytes: Long = 2L * 1024L * 1024L,
    val requestTimeoutMillis: Long = 5_000L,
    val manifestTtlSeconds: Long = 300L,
    val diskTtlSeconds: Long = 30L * 24L * 60L * 60L,
    val memoryEntries: Int = 128
)
