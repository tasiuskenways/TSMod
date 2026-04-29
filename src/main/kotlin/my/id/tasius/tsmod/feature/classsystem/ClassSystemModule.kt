package my.id.tasius.tsmod.feature.classsystem

import org.koin.dsl.module

val classSystemModule = module {
    single<ClassService> { ConfigBackedClassService(get(), get()) }
}
