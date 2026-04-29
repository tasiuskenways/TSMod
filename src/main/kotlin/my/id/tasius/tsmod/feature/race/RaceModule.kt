package my.id.tasius.tsmod.feature.race

import org.koin.dsl.module

val raceModule = module {
    single<RaceService> { ConfigBackedRaceService(get()) }
}
