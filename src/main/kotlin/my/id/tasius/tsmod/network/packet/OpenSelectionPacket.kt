package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SelectionOption(
    val id: String,
    val displayName: String
)

data class OpenSelectionPacket(
    val classes: List<SelectionOption>,
    val races: List<SelectionOption>
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        buf.writeVarInt(classes.size)
        classes.forEach { option ->
            buf.writeString(option.id)
            buf.writeString(option.displayName)
        }

        buf.writeVarInt(races.size)
        races.forEach { option ->
            buf.writeString(option.id)
            buf.writeString(option.displayName)
        }
    }

    companion object {
        val ID = CustomPayload.Id<OpenSelectionPacket>(modId("open_selection"))
        val CODEC: PacketCodec<RegistryByteBuf, OpenSelectionPacket> =
            PacketCodec.of(OpenSelectionPacket::write, ::OpenSelectionPacket)

        private fun OpenSelectionPacket(buf: RegistryByteBuf): OpenSelectionPacket {
            val classes = buildList {
                repeat(buf.readVarInt()) {
                    add(SelectionOption(buf.readString(), buf.readString()))
                }
            }
            val races = buildList {
                repeat(buf.readVarInt()) {
                    add(SelectionOption(buf.readString(), buf.readString()))
                }
            }
            return OpenSelectionPacket(classes, races)
        }
    }
}
