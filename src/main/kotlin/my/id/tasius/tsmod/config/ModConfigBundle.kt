package my.id.tasius.tsmod.config

data class ModConfigBundle(
    val classes: List<ClassConfig>,
    val races: List<RaceConfig>,
    val ui: UiConfig,
    val logging: LoggingConfig = LoggingConfig(),
    val assetPipeline: AssetPipelineConfig = AssetPipelineConfig()
)
