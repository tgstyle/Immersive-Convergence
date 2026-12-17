package com.immersiveconvergence.api.network;

import com.immersiveconvergence.api.block.IOSDSyncSource;
import com.immersiveconvergence.core.util.ICLib;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageOSDSync(BlockPos pos, CompoundTag tag) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MessageOSDSync> TYPE = new CustomPacketPayload.Type<>(ICLib.rl("osd_sync"));
    public static final StreamCodec<ByteBuf, MessageOSDSync> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            MessageOSDSync::pos,
            ByteBufCodecs.COMPOUND_TAG,
            MessageOSDSync::tag,
            MessageOSDSync::new
    );

    @Override @Nonnull public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(MessageOSDSync message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            if (level.getBlockEntity(message.pos()) instanceof IOSDSyncSource osd) { osd.receiveOSDSync(message.tag(), level.registryAccess()); }
        });
    }
}
