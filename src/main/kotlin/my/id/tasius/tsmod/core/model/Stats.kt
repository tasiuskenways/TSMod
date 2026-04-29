package my.id.tasius.tsmod.core.model

data class Stats(
    val speed: Float = 0f,
    val agility: Float = 0f,
    val strength: Float = 0f,
    val vitality: Float = 0f
) {
    operator fun plus(other: Stats): Stats = Stats(
        speed = speed + other.speed,
        agility = agility + other.agility,
        strength = strength + other.strength,
        vitality = vitality + other.vitality
    )
}
