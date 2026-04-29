package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.core.logging.LoggerFactory
import net.minecraft.client.option.KeyBinding
import org.koin.dsl.module

val hudModule = module {
    single { HudLayoutController(get(), KeyBinding("key.tsmod.placeholder", -1, "category.tsmod")) }
    single { HudIconProvider(get(), get<LoggerFactory>().tagged("hud")) }
    factory { (dragKey: KeyBinding) ->
        val layoutController: HudLayoutController = get()
        // Inject the real drag key once available
        layoutController.updateDragKey(dragKey)
        RpgHudRenderer(layoutController, get())
    }
}
