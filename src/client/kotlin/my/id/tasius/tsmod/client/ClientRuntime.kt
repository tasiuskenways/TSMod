package my.id.tasius.tsmod.client

import my.id.tasius.tsmod.feature.hud.RpgHudRenderer
import my.id.tasius.tsmod.feature.hud.SelectionScreen
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.option.KeyBinding
import org.koin.core.Koin
import org.koin.core.parameter.parametersOf

object ClientRuntime {
    private var initialized = false
    private lateinit var hudRenderer: RpgHudRenderer

    fun initialize(koin: Koin, dragKey: KeyBinding) {
        if (initialized) {
            return
        }
        hudRenderer = koin.get { parametersOf(dragKey) }
        initialized = true
    }

    fun tick() {
        if (!initialized) {
            return
        }
        hudRenderer.tick()
        ensureSelectionScreen()
    }

    fun renderHud(context: DrawContext) {
        if (!initialized) {
            return
        }
        hudRenderer.render(context, ClientStateCache.playerState)
    }

    private fun ensureSelectionScreen() {
        val client = MinecraftClient.getInstance()
        val selectionState = ClientStateCache.selectionState ?: return
        if (client.player == null) {
            return
        }
        if (client.currentScreen !is SelectionScreen) {
            client.setScreen(SelectionScreen(selectionState.classes, selectionState.races))
        }
    }
}
