package com.immersiveconvergence.api.network;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.client.ICSoundHandler;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

@SuppressWarnings("unused") public class MessageStopSound implements IMessage {
    BlockPos pos;

    public MessageStopSound(BlockPos tile) { this.pos = tile; }

    public MessageStopSound() {}

    @Override public void fromBytes(ByteBuf buf) { this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()); }

    @Override public void toBytes(ByteBuf buf) { buf.writeInt(pos.getX()).writeInt(pos.getY()).writeInt(pos.getZ()); }

    public static class HandlerClient implements IMessageHandler<MessageStopSound, IMessage> {
        @Override public IMessage onMessage(MessageStopSound message, MessageContext ctx) {
            ImmersiveConvergence.proxy.scheduleClient(() -> ICSoundHandler.stopSound(message.pos));
            return null;
        }
    }
}
