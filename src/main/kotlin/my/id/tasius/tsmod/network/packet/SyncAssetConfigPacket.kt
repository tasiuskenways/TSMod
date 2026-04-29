package my.id.tasius.tsmod.network.packet

import my.id.tasius.tsmod.config.AssetPipelineConfig
import my.id.tasius.tsmod.utils.modId
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class SyncAssetConfigPacket(
    val config: AssetPipelineConfig
) : CustomPayload {
    override fun getId(): CustomPayload.Id<out CustomPayload> = ID

    private fun write(buf: RegistryByteBuf) {
        buf.writeBoolean(config.enabled)
        buf.writeBoolean(config.offlineMode)
        buf.writeString(config.manifestUrl)
        buf.writeVarInt(config.allowedHosts.size)
        config.allowedHosts.forEach { buf.writeString(it) }
        buf.writeLong(config.maxFileBytes)
        buf.writeLong(config.requestTimeoutMillis)
        buf.writeLong(config.manifestTtlSeconds)
        buf.writeLong(config.diskTtlSeconds)
        buf.writeVarInt(config.memoryEntries)
    }

    companion object {
        val ID = CustomPayload.Id<SyncAssetConfigPacket>(modId("sync_asset_config"))
        val CODEC: PacketCodec<RegistryByteBuf, SyncAssetConfigPacket> =
            PacketCodec.of(SyncAssetConfigPacket::write, ::SyncAssetConfigPacket)

        private fun SyncAssetConfigPacket(buf: RegistryByteBuf): SyncAssetConfigPacket = SyncAssetConfigPacket(
            config = AssetPipelineConfig(
                enabled = buf.readBoolean(),
                offlineMode = buf.readBoolean(),
                manifestUrl = buf.readString(),
                allowedHosts = (0 until buf.readVarInt()).map { buf.readString() },
                maxFileBytes = buf.readLong(),
                requestTimeoutMillis = buf.readLong(),
                manifestTtlSeconds = buf.readLong(),
                diskTtlSeconds = buf.readLong(),
                memoryEntries = buf.readVarInt()
            )
        )
    }
}
