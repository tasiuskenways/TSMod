package my.id.tasius.tsmod.game.item

import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import my.id.tasius.tsmod.utils.modId
import net.minecraft.item.Item
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

object ModItems {
    lateinit var CLASS_CHANGER: Item
        private set

    fun register(classService: ClassService, lifecycleManager: PlayerLifecycleManager) {
        if (::CLASS_CHANGER.isInitialized) {
            return
        }

        CLASS_CHANGER = Registry.register(
            Registries.ITEM,
            modId("class_changer"),
            ClassChangerItem(
                Item.Settings().maxCount(1),
                classService,
                lifecycleManager
            )
        )
    }
}
