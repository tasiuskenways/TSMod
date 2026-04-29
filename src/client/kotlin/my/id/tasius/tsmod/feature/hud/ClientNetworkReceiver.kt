package my.id.tasius.tsmod.feature.hud

import my.id.tasius.tsmod.client.ClientStateCache
import my.id.tasius.tsmod.client.SelectionState
import my.id.tasius.tsmod.di.TsmodApp
import my.id.tasius.tsmod.feature.assetpipeline.AssetLoader
import my.id.tasius.tsmod.feature.assetpipeline.AssetManifestService
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.feature.race.RaceService
import my.id.tasius.tsmod.network.packet.*
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.MinecraftClient

object ClientNetworkReceiver {
    fun register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncAssetConfigPacket.ID) { payload, _ ->
            val koin = TsmodApp.koin
            koin.getOrNull<AssetManifestService>()?.updateConfig(payload.config)
            val loader = koin.getOrNull<AssetLoader>()
            loader?.updateConfig(payload.config)
            loader?.clearCache() // Force reload everything when config arrives
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncFullConfigPacket.ID) { payload, _ ->
            val koin = TsmodApp.koin
            koin.getOrNull<ClassService>()?.updateConfig(payload.classes)
            koin.getOrNull<RaceService>()?.updateConfig(payload.races)
            koin.getOrNull<HudLayoutController>()?.updateBarTextures(payload.barTextures)
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncPlayerStatePacket.ID) { payload, _ ->
            ClientStateCache.playerState = ClientPlayerState(
                health = payload.health,
                hunger = payload.hunger,
                resource = payload.resource,
                resourceMax = payload.resourceMax,
                classId = payload.classId,
                classIcon = payload.classIcon,
                classAssetKey = payload.classAssetKey,
                raceId = payload.raceId
            )
            if (payload.classId != "unassigned" && payload.raceId != "unassigned") {
                ClientStateCache.selectionState = null
                val currentScreen = MinecraftClient.getInstance().currentScreen
                if (currentScreen is SelectionScreen) {
                    currentScreen.closeAfterSelection()
                }
            }
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncPlayerDisplayPacket.ID) { payload, _ ->
            ClientStateCache.displayInfo[payload.playerId] = PlayerDisplayInfo(
                classId = payload.classId,
                raceId = payload.raceId,
                visible = payload.visible
            )
        }

        ClientPlayNetworking.registerGlobalReceiver(OpenSelectionPacket.ID) { payload, _ ->
            ClientStateCache.selectionState = SelectionState(payload.classes, payload.races)
            MinecraftClient.getInstance().setScreen(SelectionScreen(payload.classes, payload.races))
        }
    }
}
