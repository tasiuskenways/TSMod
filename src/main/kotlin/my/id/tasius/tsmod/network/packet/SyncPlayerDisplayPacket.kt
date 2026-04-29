package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SyncPlayerDisplayPacket(
    val playerId: java.util.UUID,
    val classId: String,
    val raceId: String,
    val visible: Boolean
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        buf.writeUuid(playerId)
        buf.writeString(classId)
        buf.writeString(raceId)
        buf.writeBoolean(visible)
    }

    companion object {
        val ID = CustomPayload.Id<SyncPlayerDisplayPacket>(modId("sync_player_display"))
        val CODEC: PacketCodec<RegistryByteBuf, SyncPlayerDisplayPacket> =
            PacketCodec.of(SyncPlayerDisplayPacket::write, ::SyncPlayerDisplayPacket)

        private fun SyncPlayerDisplayPacket(buf: RegistryByteBuf): SyncPlayerDisplayPacket = SyncPlayerDisplayPacket(
            playerId = buf.readUuid(),
            classId = buf.readString(),
            raceId = buf.readString(),
            visible = buf.readBoolean()
        )
    }
}
