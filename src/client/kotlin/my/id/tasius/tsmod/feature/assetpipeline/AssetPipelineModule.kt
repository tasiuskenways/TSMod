package my.id.tasius.tsmod.feature.assetpipeline

import my.id.tasius.tsmod.core.dispatcher.DispatcherProvider
import my.id.tasius.tsmod.core.dispatcher.MinecraftDispatcherProvider
import my.id.tasius.tsmod.core.logging.LoggerFactory
import org.koin.dsl.module

val assetPipelineModule = module {
    single<DispatcherProvider> { MinecraftDispatcherProvider() }
    single<CacheManager> { DiskAndMemoryCacheManager(get(), get(), get<LoggerFactory>().tagged("asset-pipeline")) }
    single<AssetManifestService> { CdnAssetManifestService(get(), get(), get<LoggerFactory>().tagged("asset-pipeline")) }
    single<AssetResolver> { ManifestAssetResolver(get()) }
    single<AssetLoader> { CdnAssetLoader(get(), get(), get(), get(), get<LoggerFactory>().tagged("asset-pipeline")) }
}
