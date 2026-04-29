package my.id.tasius.tsmod.client

import my.id.tasius.tsmod.di.TsmodApp
import my.id.tasius.tsmod.feature.assetpipeline.assetPipelineModule
import my.id.tasius.tsmod.feature.hud.ClientNetworkReceiver
import my.id.tasius.tsmod.feature.hud.hudModule
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import org.lwjgl.glfw.GLFW

class TsmodClient : ClientModInitializer {
    override fun onInitializeClient() {
        TsmodApp.start()
        TsmodApp.loadModules(listOf(assetPipelineModule, hudModule))

        val dragKey = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "key.tsmod.drag_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.tsmod"
            )
        )

        ClientRuntime.initialize(TsmodApp.koin, dragKey)
        ClientNetworkReceiver.register()
        ClientTickEvents.END_CLIENT_TICK.register {
            ClientRuntime.tick()
        }
    }
}
