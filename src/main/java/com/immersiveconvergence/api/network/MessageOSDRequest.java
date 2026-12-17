package com.immersiveconvergence.api.network;

import com.immersiveconvergence.api.block.IOSDSyncSource;
import com.immersiveconvergence.core.util.ICLib;

import io.netty.buffer.ByteBuf;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageOSDRequest(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MessageOSDRequest> TYPE = new CustomPacketPayload.Type<>(ICLib.rl("osd_request"));
    public static final StreamCodec<ByteBuf, MessageOSDRequest> STREAM_CODEC = BlockPos.STREAM_CODEC.map(MessageOSDRequest::new, MessageOSDRequest::pos);

    @Override @Nonnull public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void send(BlockPos pos) { ICChannel.sendToServer(new MessageOSDRequest(pos)); }

    public static void handle(MessageOSDRequest message, IPayloadContext context) {
        ServerPlayer player = (ServerPlayer) context.player();
        context.enqueueWork(() -> {
            Level level = player.level();
            if (level.isLoaded(message.pos()) && level.getBlockEntity(message.pos()) instanceof IOSDSyncSource osd) { ICChannel.sendToPlayer(player, new MessageOSDSync(message.pos(), osd.osdSyncTag(level.registryAccess()))); }
        });
    }
}
