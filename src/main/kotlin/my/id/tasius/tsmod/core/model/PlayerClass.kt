package my.id.tasius.tsmod.core.model

data class PlayerClass(
    val id: String,
    val displayName: String,
    val resourceType: ResourceType,
    val stats: Stats = Stats(),
    val icon: String = DEFAULT_ICON,
    val assetKey: String = DEFAULT_ASSET_KEY,
    val maxResource: Float = 100f,
    val regenerationPerTick: Float = 0.15f
) {
    companion object {
        const val DEFAULT_ICON = "minecraft:textures/item/bow.png"
        const val DEFAULT_ASSET_KEY = "class.default.icon"

        val UNASSIGNED = PlayerClass(
            id = "unassigned",
            displayName = "Unassigned",
            resourceType = ResourceType.MANA
        )
    }
}
