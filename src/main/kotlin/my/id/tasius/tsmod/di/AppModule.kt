package my.id.tasius.tsmod.di

import my.id.tasius.tsmod.core.coreModule
import my.id.tasius.tsmod.feature.classsystem.classSystemModule
import my.id.tasius.tsmod.feature.race.raceModule
import my.id.tasius.tsmod.feature.resource.resourceModule
import my.id.tasius.tsmod.game.gameModule

val appModule = listOf(coreModule, classSystemModule, raceModule, resourceModule, gameModule)
