package my.id.tasius.tsmod

import my.id.tasius.tsmod.di.TsmodApp
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.game.command.ModCommands
import my.id.tasius.tsmod.game.item.ModItems
import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import my.id.tasius.tsmod.game.persistence.PersistentPlayerDataRepository
import my.id.tasius.tsmod.network.NetworkHandler
import my.id.tasius.tsmod.utils.MOD_ID
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import org.slf4j.LoggerFactory

class Tsmod : ModInitializer {
    override fun onInitialize() {
        TsmodApp.start()

        val logger = LoggerFactory.getLogger(MOD_ID)
        val repository = TsmodApp.koin.get<PersistentPlayerDataRepository>()
        val lifecycleManager = TsmodApp.koin.get<PlayerLifecycleManager>()
        val classService = TsmodApp.koin.get<ClassService>()
        val raceService = TsmodApp.koin.get<my.id.tasius.tsmod.feature.race.RaceService>()

        NetworkHandler.register()
        NetworkHandler.registerServerReceivers(lifecycleManager, classService, raceService)
        ModItems.register(classService, lifecycleManager)

        ServerLifecycleEvents.SERVER_STARTING.register { server ->
            repository.attach(server)
        }

        ServerPlayConnectionEvents.JOIN.register { handler, _, _ ->
            lifecycleManager.onJoin(handler.player)
        }

        ServerPlayConnectionEvents.DISCONNECT.register { handler, _ ->
            lifecycleManager.onLeave(handler.player)
        }

        ServerPlayerEvents.COPY_FROM.register { oldPlayer, newPlayer, alive ->
            if (!alive) {
                lifecycleManager.copy(oldPlayer.uuid, newPlayer.uuid)
            }
        }

        ServerTickEvents.END_SERVER_TICK.register { server ->
            server.playerManager.playerList.forEach(lifecycleManager::onTick)
        }

        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            ModCommands.register(dispatcher, classService, lifecycleManager)
        }

        logger.info("Initialized {} RPG runtime", MOD_ID)
    }
}
