package my.id.tasius.tsmod.feature.resource

import org.koin.dsl.module

val resourceModule = module {
    single { ResourceSystem(get()) }
}
