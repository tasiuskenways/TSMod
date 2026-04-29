package my.id.tasius.tsmod.core.model

data class PlayerProfile(
    val playerClass: PlayerClass,
    val race: Race
) {
    fun getEffectiveStats(): Stats = playerClass.stats + race.stats
}
