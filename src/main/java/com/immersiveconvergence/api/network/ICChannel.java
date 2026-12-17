package com.immersiveconvergence.api.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ICChannel {
    private ICChannel() {}

    public static void sendToServer(CustomPacketPayload message) { if (message != null) { PacketDistributor.sendToServer(message); } }

    public static void sendToPlayer(Player player, CustomPacketPayload message) { if (player instanceof ServerPlayer serverPlayer && message != null) { PacketDistributor.sendToPlayer(serverPlayer, message); } }
}
