package my.id.tasius.tsmod.game

import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import my.id.tasius.tsmod.game.persistence.PersistentPlayerDataRepository
import my.id.tasius.tsmod.game.persistence.PlayerDataRepository
import my.id.tasius.tsmod.game.persistence.PlayerDefaults
import my.id.tasius.tsmod.network.NetworkHandler
import org.koin.dsl.module

val gameModule = module {
    single { PlayerDefaults(get(), get()) }
    single { NetworkHandler() }
    single<PersistentPlayerDataRepository> { PersistentPlayerDataRepository(get(), get(), get()) }
    single<PlayerDataRepository> { get<PersistentPlayerDataRepository>() }
    single { PlayerLifecycleManager(get(), get(), get(), get(), get(), get()) }
}
