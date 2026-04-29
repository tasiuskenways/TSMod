package my.id.tasius.tsmod.game.item

import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.text.Text
import net.minecraft.util.Hand
import net.minecraft.util.TypedActionResult
import net.minecraft.world.World

class ClassChangerItem(
    settings: Settings,
    private val classService: ClassService,
    private val lifecycleManager: PlayerLifecycleManager
) : Item(settings) {
    override fun use(world: World, user: PlayerEntity, hand: Hand): TypedActionResult<ItemStack> {
        val stack = user.getStackInHand(hand)
        if (world.isClient || user !is ServerPlayerEntity) {
            return TypedActionResult.success(stack, world.isClient)
        }

        val context = lifecycleManager.getContext(user) ?: return TypedActionResult.pass(stack)
        val classes = classService.getAll()
        val currentIndex = classes.indexOfFirst { it.id == context.profile.playerClass.id }.coerceAtLeast(0)
        val nextClass = classes[(currentIndex + 1) % classes.size]

        classService.assign(context, nextClass.id)
        lifecycleManager.sync(user)
        lifecycleManager.syncDisplayInfo(user)
        user.sendMessage(Text.literal("Class changed to ${nextClass.displayName}"), true)
        return TypedActionResult.success(stack, false)
    }
}
