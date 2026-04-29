package my.id.tasius.tsmod.feature.hud

import net.minecraft.client.gui.DrawContext

interface HudRenderer {
    fun render(context: DrawContext, state: ClientPlayerState)
}
