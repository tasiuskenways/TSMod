package my.id.tasius.tsmod.game.lifecycle

import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.feature.race.RaceService
import my.id.tasius.tsmod.feature.resource.ResourceSystem
import my.id.tasius.tsmod.game.persistence.PlayerDataRepository
import my.id.tasius.tsmod.network.NetworkHandler
import net.minecraft.server.network.ServerPlayerEntity
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class PlayerLifecycleManager(
    private val config: ModConfigBundle,
    private val repository: PlayerDataRepository,
    private val classService: ClassService,
    private val raceService: RaceService,
    private val resourceSystem: ResourceSystem,
    private val networkHandler: NetworkHandler
) {
    private val contexts = ConcurrentHashMap<UUID, my.id.tasius.tsmod.core.model.PlayerContext>()

    fun onJoin(player: ServerPlayerEntity) {
        networkHandler.syncAssetConfig(player, config.assetPipeline)
        networkHandler.syncFullConfig(player, config)
        val context = repository.load(player.uuid)
        contexts[player.uuid] = context
        if (requiresSelection(context)) {
            sync(player)
            networkHandler.openSelection(player, classService.getAll(), raceService.getAll())
        } else {
            sync(player)
            syncDisplayInfo(player)
        }
    }

    fun onLeave(player: ServerPlayerEntity) {
        contexts.remove(player.uuid)?.let(repository::save)
    }

    fun onTick(player: ServerPlayerEntity) {
        val context = contexts[player.uuid] ?: return
        if (requiresSelection(context)) {
            if (player.age % 20 == 0) {
                sync(player)
            }
            return
        }
        resourceSystem.tick(context)
        if (player.age % 10 == 0) {
            sync(player)
        }
        if (player.age % 20 == 0) {
            syncDisplayInfoToTracking(player)
        }
    }

    fun sync(player: ServerPlayerEntity) {
        val context = contexts[player.uuid] ?: return
        networkHandler.syncPlayerState(player, context)
    }

    fun syncDisplayInfo(player: ServerPlayerEntity) {
        val context = contexts[player.uuid] ?: return
        networkHandler.syncDisplayInfo(player.server.playerManager.playerList, player.uuid, context)
    }

    fun syncDisplayInfoToTracking(player: ServerPlayerEntity) {
        val context = contexts[player.uuid] ?: return
        networkHandler.syncDisplayInfo(player.server.playerManager.playerList, player.uuid, context)
    }

    fun getContext(player: ServerPlayerEntity) = contexts[player.uuid]

    fun getContext(uuid: UUID) = contexts[uuid]

    fun copy(from: UUID, to: UUID) {
        contexts[from]?.copy(id = to)?.let { repository.save(it) }
    }

    fun applySelection(player: ServerPlayerEntity, classId: String, raceId: String) {
        val context = contexts[player.uuid] ?: return
        classService.assign(context, classId)
        raceService.assign(context, raceId)
        repository.save(context)
        sync(player)
        syncDisplayInfo(player)
    }

    private fun requiresSelection(context: my.id.tasius.tsmod.core.model.PlayerContext): Boolean {
        return context.profile.playerClass.id == "unassigned" || context.profile.race.id == "unassigned"
    }
}
