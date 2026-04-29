package my.id.tasius.tsmod.mixin.client

import my.id.tasius.tsmod.client.ClientStateCache
import net.minecraft.client.MinecraftClient
import net.minecraft.client.font.TextRenderer
import net.minecraft.client.network.AbstractClientPlayerEntity
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.render.entity.PlayerEntityRenderer
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.text.Text
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(PlayerEntityRenderer::class)
abstract class PlayerEntityRendererMixin {
    @Inject(method = ["renderLabelIfPresent"], at = [At("TAIL")])
    private fun renderRpgLabel(
        player: AbstractClientPlayerEntity,
        text: Text,
        matrices: MatrixStack,
        vertexConsumers: VertexConsumerProvider,
        light: Int,
        tickDelta: Float,
        ci: CallbackInfo
    ) {
        val info = ClientStateCache.displayInfo[player.uuid] ?: return
        if (!info.visible) {
            return
        }

        val renderer = MinecraftClient.getInstance().textRenderer
        val label = "${info.classId.uppercase()} / ${info.raceId.uppercase()}"
        matrices.push()
        matrices.translate(0.0, 0.28, 0.0)
        val x = (-renderer.getWidth(label) / 2).toFloat()
        renderer.draw(
            label,
            x,
            0f,
            0xFFFFFF,
            false,
            matrices.peek().positionMatrix,
            vertexConsumers,
            TextRenderer.TextLayerType.SEE_THROUGH,
            0,
            light
        )
        matrices.pop()
    }
}
