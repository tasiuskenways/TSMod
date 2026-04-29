package my.id.tasius.tsmod.core.model

import java.util.*

data class PlayerContext(
    val id: UUID,
    var profile: PlayerProfile,
    val resources: MutableMap<ResourceType, ResourcePool>
) {
    fun activeResource(): ResourcePool? = resources[profile.playerClass.resourceType]
}
