package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.client.ClientStateCache
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.text.Text
import net.minecraft.util.Identifier

class RpgHudRenderer(
    private val layoutController: HudLayoutController,
    private val iconProvider: HudIconProvider
) : HudRenderer {
    fun tick() {
        layoutController.tick()
        
        // Pre-request texture in tick to avoid mid-render registration
        val state = ClientStateCache.playerState
        if (state.classAssetKey.isNotBlank()) {
            iconProvider.textureFor(state.classAssetKey, state.classIcon)
        }
    }

    override fun render(context: DrawContext, state: ClientPlayerState) {
        val client = MinecraftClient.getInstance()
        val player = client.player ?: return
        val resolvedState = state.copy(
            health = player.health,
            hunger = player.hungerManager.foodLevel.toFloat()
        )
        val config = layoutController.uiConfig
        val x = config.hud.x
        val y = config.hud.y
        val barX = x + 46
        val healthWidth = 160
        val healthHeight = 16
        val hungerWidth = 126
        val hungerHeight = 4
        val manaWidth = 108
        val manaHeight = 10

        layoutController.beginFrame(x - 4, y - 6, healthWidth + 56, 44)

        drawIconPlate(context, x, y + 2)
        drawFramedBar(
            context = context,
            x = barX,
            y = y + 1,
            width = hungerWidth,
            height = hungerHeight,
            ratio = resolvedState.hunger / 20f,
            fillColor = 0xFFF3F1E8.toInt(),
            shadowColor = 0xFFB9B3A5.toInt(),
            texturePath = config.textures.hunger,
            pointed = false
        )
        drawFramedBar(
            context = context,
            x = barX,
            y = y + 7,
            width = healthWidth,
            height = healthHeight,
            ratio = resolvedState.health / player.maxHealth,
            fillColor = 0xFFC91018.toInt(),
            shadowColor = 0xFF7B0B12.toInt(),
            texturePath = config.textures.health,
            pointed = true
        )
        drawFramedBar(
            context = context,
            x = barX + 8,
            y = y + 26,
            width = manaWidth,
            height = manaHeight,
            ratio = safeRatio(resolvedState.resource, resolvedState.resourceMax),
            fillColor = 0xFF1E88E5.toInt(),
            shadowColor = 0xFF0B4E86.toInt(),
            texturePath = config.textures.resource,
            pointed = true
        )

        // Isolation for icon rendering
        context.draw()
        val iconId = runCatching { iconProvider.textureFor(resolvedState.classAssetKey, resolvedState.classIcon) }.getOrElse { HudIconProvider.DEFAULT_ICON }
        
        // Safety check for valid GL ID to avoid GL_INVALID_OPERATION
        val texture = client.textureManager.getOrDefault(iconId, null)
        if (texture != null && texture.glId != -1) {
            context.drawTexture(iconId, x + 8, y + 8, 28, 28, 0f, 0f, 28, 28, 28, 28)
        } else {
            // If the requested icon is invalid/not-yet-ready, draw the default one as a safe fallback
            context.drawTexture(HudIconProvider.DEFAULT_ICON, x + 8, y + 8, 28, 28, 0f, 0f, 28, 28, 28, 28)
        }
        context.draw()

        context.drawText(client.textRenderer, Text.literal(labelText(resolvedState.classId, "Class")), barX + healthWidth + 12, y + 7, 0xFFF0E6C8.toInt(), false)
        context.drawText(client.textRenderer, Text.literal(labelText(resolvedState.raceId, "Race")), barX + manaWidth + 18, y + 25, 0xFFD0D7E6.toInt(), false)

        if (layoutController.isDragMode()) {
            context.drawBorder(x - 6, y - 2, healthWidth + 74, 42, 0xFFFFFF00.toInt())
        }
    }

    private fun drawFramedBar(
        context: DrawContext,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        ratio: Float,
        fillColor: Int,
        shadowColor: Int,
        texturePath: String,
        pointed: Boolean
    ) {
        val clamped = ratio.coerceIn(0f, 1f)
        val innerLeft = x + 3
        val innerTop = y + 2
        val innerHeight = (height - 4).coerceAtLeast(1)
        val capWidth = if (pointed) 10 else 0
        val innerWidth = (width - 6 - capWidth).coerceAtLeast(1)
        val fillWidth = (innerWidth * clamped).toInt().coerceIn(0, innerWidth)

        drawOuterFrame(context, x, y, width, height, pointed)

        val textureId = Identifier.tryParse(texturePath)
        if (textureId != null && texturePath.isNotBlank()) {
            context.drawTexture(textureId, innerLeft, innerTop, 0f, 0f, innerWidth, innerHeight, innerWidth, innerHeight)
            if (fillWidth > 0) {
                context.drawTexture(textureId, innerLeft, innerTop, 0f, 0f, fillWidth, innerHeight, innerWidth, innerHeight)
            }
            if (pointed && clamped > 0.94f) {
                drawPointedCap(context, x + width - capWidth - 3, innerTop, capWidth, innerHeight, fillColor, shadowColor)
            }
            return
        }

        context.fill(innerLeft, innerTop, innerLeft + innerWidth, innerTop + innerHeight, 0xFF090909.toInt())

        if (fillWidth > 0) {
            context.fill(innerLeft, innerTop, innerLeft + fillWidth, innerTop + innerHeight, fillColor)
            context.fill(innerLeft, innerTop + innerHeight - 2, innerLeft + fillWidth, innerTop + innerHeight, shadowColor)
            context.fill(innerLeft, innerTop, innerLeft + fillWidth, innerTop + 1, brighten(fillColor))
        }

        if (pointed && clamped > 0.02f) {
            val capStart = (innerLeft + fillWidth - 2).coerceAtMost(x + width - capWidth - 3)
            drawPointedCap(context, capStart, innerTop, capWidth, innerHeight, fillColor, shadowColor)
        }
    }

    private fun drawOuterFrame(context: DrawContext, x: Int, y: Int, width: Int, height: Int, pointed: Boolean) {
        val frame = 0xFF8A8A7C.toInt()
        val shadow = 0xFF242424.toInt()
        context.fill(x, y, x + width, y + height, frame)
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, shadow)
        context.fill(x + 2, y + 2, x + width - 2, y + height - 2, 0xFF000000.toInt())

        if (pointed) {
            val right = x + width
            context.fill(right - 10, y + 1, right - 6, y + height - 1, frame)
            context.fill(right - 6, y + 2, right - 3, y + height - 2, shadow)
            context.fill(right - 3, y + 3, right, y + height - 3, 0xFF000000.toInt())
        }
    }

    private fun drawIconPlate(context: DrawContext, x: Int, y: Int) {
        context.fill(x, y, x + 40, y + 40, 0xFF6B715E.toInt())
        context.fill(x + 2, y + 2, x + 38, y + 38, 0xFF1C1C1C.toInt())
        context.fill(x + 4, y + 4, x + 36, y + 36, 0xFF090909.toInt())
        context.drawBorder(x, y, 40, 40, 0xFFA9AA84.toInt())
    }

    private fun drawPointedCap(
        context: DrawContext,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        color: Int,
        shadowColor: Int
    ) {
        for (step in 0 until width) {
            val inset = step / 2
            val startX = x + step
            val startY = y + inset
            val endY = y + height - inset
            if (startY < endY) {
                context.fill(startX, startY, startX + 1, endY, color)
                if (step >= width / 2) {
                    context.fill(startX, endY - 2, startX + 1, endY, shadowColor)
                }
            }
        }
    }

    private fun brighten(color: Int): Int {
        val a = color ushr 24 and 0xFF
        val r = (color ushr 16 and 0xFF).coerceAtMost(255)
        val g = (color ushr 8 and 0xFF).coerceAtMost(255)
        val b = (color and 0xFF).coerceAtMost(255)
        return (a shl 24) or ((r + 28).coerceAtMost(255) shl 16) or ((g + 28).coerceAtMost(255) shl 8) or (b + 28).coerceAtMost(255)
    }

    private fun safeRatio(current: Float, max: Float): Float {
        if (max <= 0f) {
            return 0f
        }
        return current / max
    }

    private fun labelText(value: String, fallback: String): String {
        return if (value == "unassigned") fallback else value.uppercase()
    }
}
