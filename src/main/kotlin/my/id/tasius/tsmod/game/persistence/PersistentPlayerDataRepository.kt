package my.id.tasius.tsmod.game.persistence

import my.id.tasius.tsmod.core.model.*
import my.id.tasius.tsmod.feature.classsystem.ClassService
import my.id.tasius.tsmod.feature.race.RaceService
import net.minecraft.nbt.NbtCompound
import net.minecraft.registry.RegistryWrapper
import net.minecraft.server.MinecraftServer
import net.minecraft.world.PersistentState
import java.util.*

class PersistentPlayerDataRepository(
    private val classService: ClassService,
    private val raceService: RaceService,
    private val defaults: PlayerDefaults
) : PlayerDataRepository {
    private var server: MinecraftServer? = null

    fun attach(server: MinecraftServer) {
        this.server = server
    }

    override fun load(uuid: UUID): PlayerContext {
        val state = playerState()
        val entry = state.players[uuid] ?: return defaults.create(uuid)

        val classId = entry.getString("classId")
        val raceId = entry.getString("raceId")
        val playerClass = classService.getById(classId) ?: defaults.defaultClass()
        val race = raceService.getById(raceId) ?: defaults.defaultRace()
        val resourceType = entry.getString("resourceType").let { raw ->
            ResourceType.entries.firstOrNull { it.name == raw } ?: playerClass.resourceType
        }
        val max = entry.getFloat("resourceMax")
        val current = entry.getFloat("resourceCurrent")

        return PlayerContext(
            id = uuid,
            profile = PlayerProfile(playerClass, race),
            resources = mutableMapOf(
                resourceType to SimpleResourcePool(resourceType, current.coerceAtMost(max), max)
            )
        )
    }

    override fun save(context: PlayerContext) {
        val state = playerState()
        val active = context.activeResource()
        val compound = NbtCompound().apply {
            putString("classId", context.profile.playerClass.id)
            putString("raceId", context.profile.race.id)
            putString("resourceType", active?.type?.name ?: context.profile.playerClass.resourceType.name)
            putFloat("resourceCurrent", active?.current ?: context.profile.playerClass.maxResource)
            putFloat("resourceMax", active?.max ?: context.profile.playerClass.maxResource)
        }
        state.players[context.id] = compound
        state.markDirty()
    }

    fun copy(from: UUID, to: UUID) {
        val state = playerState()
        state.players[from]?.copy()?.let {
            state.players[to] = it
            state.markDirty()
        }
    }

    private fun playerState(): StoredPlayerState {
        val currentServer = checkNotNull(server) { "Player data repository not attached to server yet" }
        return currentServer.overworld.persistentStateManager.getOrCreate(StoredPlayerState.TYPE, "tsmod_player_data")
    }
}

class PlayerDefaults(
    private val classService: ClassService,
    private val raceService: RaceService
) {
    fun create(uuid: UUID): PlayerContext {
        return PlayerContext(
            id = uuid,
            profile = PlayerProfile(PlayerClass.UNASSIGNED, Race.UNASSIGNED),
            resources = mutableMapOf()
        )
    }

    fun defaultClass(): PlayerClass = PlayerClass.UNASSIGNED
    fun defaultRace(): Race = Race.UNASSIGNED
}

class StoredPlayerState : PersistentState() {
    val players: MutableMap<UUID, NbtCompound> = mutableMapOf()

    override fun writeNbt(nbt: NbtCompound, registries: RegistryWrapper.WrapperLookup): NbtCompound {
        val playersTag = NbtCompound()
        players.forEach { (uuid, playerData) ->
            playersTag.put(uuid.toString(), playerData.copy())
        }
        nbt.put("players", playersTag)
        return nbt
    }

    companion object {
        val TYPE = Type(
            ::StoredPlayerState,
            { nbt: NbtCompound, _: RegistryWrapper.WrapperLookup ->
                StoredPlayerState().apply {
                    val playersTag = nbt.getCompound("players")
                    playersTag.keys.forEach { key ->
                        players[UUID.fromString(key)] = playersTag.getCompound(key)
                    }
                }
            },
            null
        )
    }
}
