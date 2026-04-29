package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.config.BarTextureConfig
import my.id.tasius.tsmod.config.ClassConfig
import my.id.tasius.tsmod.config.RaceConfig
import my.id.tasius.tsmod.core.model.ResourceType
import my.id.tasius.tsmod.core.model.Stats
import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SyncFullConfigPacket(
    val classes: List<ClassConfig>,
    val races: List<RaceConfig>,
    val barTextures: BarTextureConfig
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        // Classes
        buf.writeVarInt(classes.size)
        classes.forEach { cfg ->
            buf.writeString(cfg.id)
            buf.writeString(cfg.displayName)
            buf.writeEnumConstant(cfg.resourceType)
            buf.writeFloat(cfg.stats.speed)
            buf.writeFloat(cfg.stats.agility)
            buf.writeFloat(cfg.stats.strength)
            buf.writeFloat(cfg.stats.vitality)
            buf.writeString(cfg.icon)
            buf.writeString(cfg.assetKey)
            buf.writeFloat(cfg.maxResource)
            buf.writeFloat(cfg.regenerationPerTick)
        }

        // Races
        buf.writeVarInt(races.size)
        races.forEach { cfg ->
            buf.writeString(cfg.id)
            buf.writeString(cfg.displayName)
            buf.writeFloat(cfg.stats.speed)
            buf.writeFloat(cfg.stats.agility)
            buf.writeFloat(cfg.stats.strength)
            buf.writeFloat(cfg.stats.vitality)
        }

        // Bar Textures
        buf.writeString(barTextures.health)
        buf.writeString(barTextures.hunger)
        buf.writeString(barTextures.resource)
    }

    companion object {
        val ID = CustomPayload.Id<SyncFullConfigPacket>(modId("sync_full_config"))
        val CODEC: PacketCodec<RegistryByteBuf, SyncFullConfigPacket> =
            PacketCodec.of(SyncFullConfigPacket::write, ::SyncFullConfigPacket)

        private fun SyncFullConfigPacket(buf: RegistryByteBuf): SyncFullConfigPacket {
            val classesCount = buf.readVarInt()
            val classes = (0 until classesCount).map {
                ClassConfig(
                    id = buf.readString(),
                    displayName = buf.readString(),
                    resourceType = buf.readEnumConstant(ResourceType::class.java),
                    stats = Stats(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()),
                    icon = buf.readString(),
                    assetKey = buf.readString(),
                    maxResource = buf.readFloat(),
                    regenerationPerTick = buf.readFloat()
                )
            }

            val racesCount = buf.readVarInt()
            val races = (0 until racesCount).map {
                RaceConfig(
                    id = buf.readString(),
                    displayName = buf.readString(),
                    stats = Stats(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat())
                )
            }

            val barTextures = BarTextureConfig(
                health = buf.readString(),
                hunger = buf.readString(),
                resource = buf.readString()
            )

            return SyncFullConfigPacket(classes, races, barTextures)
        }
    }
}
