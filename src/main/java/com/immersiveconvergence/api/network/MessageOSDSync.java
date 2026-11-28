package com.immersiveconvergence.api.network;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.block.OSDBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record MessageOSDSync(BlockPos pos, CompoundTag tag) implements INetworkMessage {
    public MessageOSDSync(FriendlyByteBuf buf) { this(buf.readBlockPos(), buf.readNbt()); }

    @Override public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeNbt(tag);
    }

    @Override public void process(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || tag == null) { return; }
        ctx.enqueueWork(() -> {
            Player player = ImmersiveConvergence.proxy.getClientPlayer();
            if (player != null && player.level().getBlockEntity(pos) instanceof OSDBlockEntity osd) { osd.receiveOSDSync(tag); }
        });
    }
}
