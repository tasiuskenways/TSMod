package my.id.tasius.tsmod.network

import my.id.tasius.tsmod.config.AssetPipelineConfig
import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.core.model.PlayerClass
import my.id.tasius.tsmod.core.model.PlayerContext
import my.id.tasius.tsmod.core.model.Race
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.feature.race.RaceService
import my.id.tasius.tsmod.game.lifecycle.PlayerLifecycleManager
import my.id.tasius.tsmod.network.packet.*
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.network.ServerPlayerEntity
import java.util.*

class NetworkHandler {
    fun syncAssetConfig(player: ServerPlayerEntity, config: AssetPipelineConfig) {
        ServerPlayNetworking.send(player, SyncAssetConfigPacket(config))
    }

    fun syncFullConfig(player: ServerPlayerEntity, config: ModConfigBundle) {
        ServerPlayNetworking.send(
            player,
            SyncFullConfigPacket(
                classes = config.classes,
                races = config.races,
                barTextures = config.ui.textures
            )
        )
    }

    fun syncPlayerState(player: ServerPlayerEntity, context: PlayerContext) {
        val resource = context.activeResource()
        ServerPlayNetworking.send(
            player,
            SyncPlayerStatePacket(
                health = player.health,
                hunger = player.hungerManager.foodLevel.toFloat(),
                resource = resource?.current ?: 0f,
                resourceMax = resource?.max ?: if (context.profile.playerClass.id == "unassigned") 100f else context.profile.playerClass.maxResource,
                classId = context.profile.playerClass.id,
                classIcon = context.profile.playerClass.icon,
                classAssetKey = context.profile.playerClass.assetKey,
                raceId = context.profile.race.id
            )
        )
    }

    fun openSelection(player: ServerPlayerEntity, classes: List<PlayerClass>, races: List<Race>) {
        ServerPlayNetworking.send(
            player,
            OpenSelectionPacket(
                classes = classes.map { SelectionOption(it.id, it.displayName) },
                races = races.map { SelectionOption(it.id, it.displayName) }
            )
        )
    }

    fun syncDisplayInfo(players: Iterable<ServerPlayerEntity>, targetId: UUID, context: PlayerContext) {
        val packet = SyncPlayerDisplayPacket(
            playerId = targetId,
            classId = context.profile.playerClass.id,
            raceId = context.profile.race.id,
            visible = true
        )
        players.forEach { player -> ServerPlayNetworking.send(player, packet) }
    }

    companion object {
        fun register() {
            PayloadTypeRegistry.playS2C().register(SyncAssetConfigPacket.ID, SyncAssetConfigPacket.CODEC)
            PayloadTypeRegistry.playS2C().register(SyncFullConfigPacket.ID, SyncFullConfigPacket.CODEC)
            PayloadTypeRegistry.playS2C().register(SyncPlayerStatePacket.ID, SyncPlayerStatePacket.CODEC)
            PayloadTypeRegistry.playS2C().register(SyncPlayerDisplayPacket.ID, SyncPlayerDisplayPacket.CODEC)
            PayloadTypeRegistry.playS2C().register(OpenSelectionPacket.ID, OpenSelectionPacket.CODEC)
            PayloadTypeRegistry.playC2S().register(SubmitSelectionPacket.ID, SubmitSelectionPacket.CODEC)
        }

        fun registerServerReceivers(
            lifecycleManager: PlayerLifecycleManager,
            classService: ClassService,
            raceService: RaceService
        ) {
            ServerPlayNetworking.registerGlobalReceiver(SubmitSelectionPacket.ID) { payload, context ->
                val player = context.player()
                if (classService.getById(payload.classId) == null || raceService.getById(payload.raceId) == null) {
                    return@registerGlobalReceiver
                }
                lifecycleManager.applySelection(player, payload.classId, payload.raceId)
            }
        }
    }
}
