package my.id.tasius.tsmod.feature.hud

data class ClientPlayerState(
    val health: Float,
    val hunger: Float,
    val resource: Float,
    val resourceMax: Float,
    val classId: String,
    val classIcon: String,
    val classAssetKey: String,
    val raceId: String
) {
    companion object {
        val EMPTY = ClientPlayerState(
            health = 20f,
            hunger = 20f,
            resource = 0f,
            resourceMax = 100f,
            classId = "unassigned",
            classIcon = "tsmod:textures/gui/classes/default.png",
            classAssetKey = "class.default.icon",
            raceId = "unassigned"
        )
    }
}
