package com.immersiveconvergence.api.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import javax.annotation.Nonnull;
import java.util.function.Function;

public final class ICChannel {
    private final SimpleChannel channel;
    private int id = 0;

    public ICChannel(ResourceLocation name, String version) { channel = NetworkRegistry.ChannelBuilder.named(name).networkProtocolVersion(() -> version).serverAcceptedVersions(version::equals).clientAcceptedVersions(version::equals).simpleChannel(); }

    public <T extends INetworkMessage> void registerMessage(Class<T> type, Function<FriendlyByteBuf, T> decoder) {
        channel.registerMessage(id++, type, INetworkMessage::toBytes, decoder, (t, ctx) -> {
            t.process(ctx);
            ctx.get().setPacketHandled(true);
        });
    }

    public <MSG> void sendToPlayer(Player player, @Nonnull MSG message) { if (player instanceof ServerPlayer serverPlayer) { channel.send(PacketDistributor.PLAYER.with(() -> serverPlayer), message); } }

    public <MSG> void sendToServer(MSG message) { if (message != null) { channel.send(PacketDistributor.SERVER.noArg(), message); } }
}
