package my.id.tasius.tsmod.feature.race

import my.id.tasius.tsmod.config.RaceConfig
import my.id.tasius.tsmod.core.model.PlayerContext
import my.id.tasius.tsmod.core.model.Race

interface RaceService {
    fun assign(context: PlayerContext, raceId: String)
    fun getAll(): List<Race>
    fun getById(raceId: String): Race?
    fun updateConfig(races: List<RaceConfig>)
}
