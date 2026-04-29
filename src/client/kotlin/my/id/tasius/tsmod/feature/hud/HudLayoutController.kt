package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.config.BarTextureConfig
import my.id.tasius.tsmod.config.JsonConfigLoader
import my.id.tasius.tsmod.config.UiConfig
import net.minecraft.client.MinecraftClient
import net.minecraft.client.option.KeyBinding

class HudLayoutController(
    private val configLoader: JsonConfigLoader,
    private var dragKey: KeyBinding
) {
    private var dragMode = false
    private var dragging = false
    private var dragOffsetX = 0
    private var dragOffsetY = 0
    var uiConfig: UiConfig = configLoader.load().ui
        private set

    fun updateDragKey(key: KeyBinding) {
        this.dragKey = key
    }

    fun updateBarTextures(textures: BarTextureConfig) {
        uiConfig = uiConfig.copy(textures = textures)
    }

    fun tick() {
        while (dragKey.wasPressed()) {
            dragMode = !dragMode
            dragging = false
        }
    }

    fun beginFrame(boundsX: Int, boundsY: Int, width: Int, height: Int) {
        if (!dragMode) {
            dragging = false
            return
        }

        val client = MinecraftClient.getInstance()
        val window = client.window
        val mouseX = (client.mouse.x * window.scaledWidth / window.width).toInt()
        val mouseY = (client.mouse.y * window.scaledHeight / window.height).toInt()
        val pressed = org.lwjgl.glfw.GLFW.glfwGetMouseButton(window.handle, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_1) == org.lwjgl.glfw.GLFW.GLFW_PRESS
        val inBounds = mouseX in boundsX..(boundsX + width) && mouseY in boundsY..(boundsY + height)

        if (pressed && !dragging && inBounds) {
            dragging = true
            dragOffsetX = mouseX - uiConfig.hud.x
            dragOffsetY = mouseY - uiConfig.hud.y
        } else if (!pressed && dragging) {
            dragging = false
            configLoader.saveUiConfig(uiConfig)
        }

        if (dragging) {
            uiConfig = uiConfig.copy(
                hud = uiConfig.hud.copy(
                    x = (mouseX - dragOffsetX).coerceAtLeast(0),
                    y = (mouseY - dragOffsetY).coerceAtLeast(0)
                )
            )
        }
    }

    fun isDragMode(): Boolean = dragMode
}
