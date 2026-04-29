package my.id.tasius.tsmod.di

import org.koin.core.Koin
import org.koin.core.context.GlobalContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.module.Module

object TsmodApp {
    val koin: Koin
        get() = GlobalContext.get()

    fun start() {
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                modules(appModule)
            }
        }
    }

    fun loadModules(modules: List<Module>) {
        loadKoinModules(modules)
    }
}
