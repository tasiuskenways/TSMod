package my.id.tasius.tsmod.core.event

import my.id.tasius.tsmod.core.model.ResourceReason
import my.id.tasius.tsmod.core.model.ResourceType
import java.util.*

interface GameEvent

data class PlayerClassChangedEvent(
    val playerId: UUID,
    val previousClassId: String,
    val newClassId: String
) : GameEvent

data class ResourceChangedEvent(
    val playerId: UUID,
    val resourceType: ResourceType,
    val current: Float,
    val max: Float,
    val reason: ResourceReason
) : GameEvent
