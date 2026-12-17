package com.immersiveconvergence.api.network;

import com.immersiveconvergence.api.block.IOSDSyncSource;
import com.immersiveconvergence.core.network.PacketHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record MessageOSDRequest(BlockPos pos) implements INetworkMessage {
    public MessageOSDRequest(FriendlyByteBuf buf) { this(buf.readBlockPos()); }

    public static void send(BlockPos pos) { PacketHandler.CHANNEL.sendToServer(new MessageOSDRequest(pos)); }

    @Override public void toBytes(FriendlyByteBuf buf) { buf.writeBlockPos(pos); }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ServerPlayer player = ctx.getSender();
        if (player == null) { return; }
        ctx.enqueueWork(() -> {
            if (player.level().isLoaded(pos) && player.level().getBlockEntity(pos) instanceof IOSDSyncSource osd) { PacketHandler.CHANNEL.sendToPlayer(player, new MessageOSDSync(pos, osd.osdSyncTag())); }
        });
    }
}
