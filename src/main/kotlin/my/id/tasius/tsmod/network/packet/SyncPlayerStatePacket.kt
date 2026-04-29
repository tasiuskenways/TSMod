package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SyncPlayerStatePacket(
    val health: Float,
    val hunger: Float,
    val resource: Float,
    val resourceMax: Float,
    val classId: String,
    val classIcon: String,
    val classAssetKey: String,
    val raceId: String
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        buf.writeFloat(health)
        buf.writeFloat(hunger)
        buf.writeFloat(resource)
        buf.writeFloat(resourceMax)
        buf.writeString(classId)
        buf.writeString(classIcon)
        buf.writeString(classAssetKey)
        buf.writeString(raceId)
    }

    companion object {
        val ID = CustomPayload.Id<SyncPlayerStatePacket>(modId("sync_player_state"))
        val CODEC: PacketCodec<RegistryByteBuf, SyncPlayerStatePacket> =
            PacketCodec.of(SyncPlayerStatePacket::write, ::SyncPlayerStatePacket)

        private fun SyncPlayerStatePacket(buf: RegistryByteBuf): SyncPlayerStatePacket = SyncPlayerStatePacket(
            health = buf.readFloat(),
            hunger = buf.readFloat(),
            resource = buf.readFloat(),
            resourceMax = buf.readFloat(),
            classId = buf.readString(),
            classIcon = buf.readString(),
            classAssetKey = buf.readString(),
            raceId = buf.readString()
        )
    }
}
