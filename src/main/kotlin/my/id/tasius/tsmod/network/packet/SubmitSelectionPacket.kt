package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SubmitSelectionPacket(
    val classId: String,
    val raceId: String
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        buf.writeString(classId)
        buf.writeString(raceId)
    }

    companion object {
        val ID = CustomPayload.Id<SubmitSelectionPacket>(modId("submit_selection"))
        val CODEC: PacketCodec<RegistryByteBuf, SubmitSelectionPacket> =
            PacketCodec.of(SubmitSelectionPacket::write, ::SubmitSelectionPacket)

        private fun SubmitSelectionPacket(buf: RegistryByteBuf): SubmitSelectionPacket = SubmitSelectionPacket(
            classId = buf.readString(),
            raceId = buf.readString()
        )
    }
}
