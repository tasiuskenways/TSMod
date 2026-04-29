package my.id.tasius.tsmod.feature.race

import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.config.RaceConfig
import my.id.tasius.tsmod.core.model.PlayerContext
import my.id.tasius.tsmod.core.model.PlayerProfile
import my.id.tasius.tsmod.core.model.Race

class ConfigBackedRaceService(config: ModConfigBundle) : RaceService {
    @Volatile
    private var races = mapConfig(config.races)

    override fun updateConfig(races: List<RaceConfig>) {
        this.races = mapConfig(races)
    }

    private fun mapConfig(configList: List<RaceConfig>): Map<String, Race> {
        return configList.associate { cfg ->
            val id = cfg.id
            id to Race(
                id = id,
                displayName = cfg.displayName,
                stats = cfg.stats
            )
        }
    }

    override fun assign(context: PlayerContext, raceId: String) {
        val race = races[raceId] ?: error("Unknown race id: $raceId")
        context.profile = PlayerProfile(context.profile.playerClass, race)
    }

    override fun getAll(): List<Race> = races.values.toList()

    override fun getById(raceId: String): Race? = races[raceId]
}
