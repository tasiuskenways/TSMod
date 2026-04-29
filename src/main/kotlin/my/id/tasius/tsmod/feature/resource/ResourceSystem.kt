package my.id.tasius.tsmod.feature.resource

import my.id.tasius.tsmod.core.event.EventBus
import my.id.tasius.tsmod.core.event.ResourceChangedEvent
import my.id.tasius.tsmod.core.model.PlayerContext
import my.id.tasius.tsmod.core.model.ResourceReason

class ResourceSystem(
    private val eventBus: EventBus
) {
    fun tick(context: PlayerContext) {
        val activeResource = context.activeResource() ?: return
        val regenAmount = context.profile.playerClass.regenerationPerTick
        if (activeResource.modify(regenAmount, ResourceReason.REGEN)) {
            eventBus.publish(
                ResourceChangedEvent(
                    playerId = context.id,
                    resourceType = activeResource.type,
                    current = activeResource.current,
                    max = activeResource.max,
                    reason = ResourceReason.REGEN
                )
            )
        }
    }
}
