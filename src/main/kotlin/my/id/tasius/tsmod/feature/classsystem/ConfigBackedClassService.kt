package my.id.tasius.tsmod.feature.classsystem

import my.id.tasius.tsmod.config.ClassConfig
import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.core.event.EventBus
import my.id.tasius.tsmod.core.event.PlayerClassChangedEvent
import my.id.tasius.tsmod.core.model.PlayerClass
import my.id.tasius.tsmod.core.model.PlayerContext
import my.id.tasius.tsmod.core.model.PlayerProfile
import my.id.tasius.tsmod.core.model.SimpleResourcePool

class ConfigBackedClassService(
    config: ModConfigBundle,
    private val eventBus: EventBus
) : ClassService {
    @Volatile
    private var classes = mapConfig(config.classes)

    override fun updateConfig(classes: List<ClassConfig>) {
        this.classes = mapConfig(classes)
    }

    private fun mapConfig(configList: List<ClassConfig>): Map<String, PlayerClass> {
        return configList.associate { cfg ->
            val id = cfg.id
            id to PlayerClass(
                id = id,
                displayName = cfg.displayName,
                resourceType = cfg.resourceType,
                stats = cfg.stats,
                icon = cfg.icon,
                assetKey = cfg.assetKey.ifBlank { "class.$id.icon" },
                maxResource = cfg.maxResource,
                regenerationPerTick = cfg.regenerationPerTick
            )
        }
    }

    override fun assign(context: PlayerContext, classId: String) {
        val nextClass = classes[classId] ?: error("Unknown class id: $classId")
        val previousClass = context.profile.playerClass
        if (previousClass.id == nextClass.id) {
            return
        }

        context.profile = PlayerProfile(nextClass, context.profile.race)
        val previousPool = context.resources[nextClass.resourceType]
        context.resources.clear()
        context.resources[nextClass.resourceType] = previousPool?.let {
            SimpleResourcePool(
                type = nextClass.resourceType,
                current = it.current.coerceAtMost(nextClass.maxResource),
                max = nextClass.maxResource
            )
        } ?: SimpleResourcePool(
            type = nextClass.resourceType,
            current = nextClass.maxResource,
            max = nextClass.maxResource
        )

        eventBus.publish(PlayerClassChangedEvent(context.id, previousClass.id, nextClass.id))
    }

    override fun getAll(): List<PlayerClass> = classes.values.toList()

    override fun getById(classId: String): PlayerClass? = classes[classId]
}
