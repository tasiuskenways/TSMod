package my.id.tasius.tsmod.core

import my.id.tasius.tsmod.config.JsonConfigLoader
import my.id.tasius.tsmod.core.event.EventBus
import my.id.tasius.tsmod.core.event.SimpleEventBus
import my.id.tasius.tsmod.core.logging.LoggerFactory
import my.id.tasius.tsmod.core.logging.Slf4jFeatureLoggerFactory
import org.koin.dsl.module

val coreModule = module {
    single { JsonConfigLoader() }
    single { get<JsonConfigLoader>().load() }
    single<EventBus> { SimpleEventBus() }
    single<LoggerFactory> { Slf4jFeatureLoggerFactory(get()) }
}
