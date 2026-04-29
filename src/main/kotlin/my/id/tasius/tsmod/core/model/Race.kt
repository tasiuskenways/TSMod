package my.id.tasius.tsmod.core.model

data class Race(
    val id: String,
    val displayName: String,
    val stats: Stats = Stats()
) {
    companion object {
        val UNASSIGNED = Race(
            id = "unassigned",
            displayName = "Unassigned"
        )
    }
}
