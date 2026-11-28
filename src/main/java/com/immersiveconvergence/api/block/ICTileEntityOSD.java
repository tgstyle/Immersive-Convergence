package com.immersiveconvergence.api.block;

import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IBlockOverlayText;
import com.immersiveconvergence.api.network.BinaryTileSyncMessage;
import com.immersiveconvergence.api.network.IBinaryMessageReceiver;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import javax.annotation.Nonnull;
import java.text.DecimalFormat;

public abstract class ICTileEntityOSD extends ICTileEntityBase implements ITickable, IBlockOverlayText, IBinaryMessageReceiver {
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,##0.###");
    public long acceptedAmount = 0;
    public long lastAcceptedAmount = 0;
    public int secondCounter = 0;
    public int requestCooldown = 0;

    public void efficientMarkDirty() {
        if (world != null) { world.getChunk(this.getPos()).markDirty(); }
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) { lastAcceptedAmount = nbt.getLong("lastAcceptedAmount"); }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) { nbt.setLong("lastAcceptedAmount", lastAcceptedAmount); }

    @Override public void onLoad() {
        if (world != null && world.isRemote) { markContainingBlockForUpdate(null); }
    }

    @Override public void update() {
        if (world.isRemote) {
            if (requestCooldown > 0) { requestCooldown--; }
            return;
        }
        if (++secondCounter < 20) { return; }
        lastAcceptedAmount = acceptedAmount;
        acceptedAmount = 0;
        secondCounter = 0;
        efficientMarkDirty();
        this.markContainingBlockForUpdate(null);
    }

    protected boolean perTick() { return false; }

    protected String formattedAmount() { return NUMBER_FORMAT.format(perTick() ? lastAcceptedAmount / 20.0 : lastAcceptedAmount); }

    protected static String localize(String key, Object... args) { return new TextComponentTranslation(key, args).getUnformattedText(); }

    protected void requestOverlaySync() {
        if (requestCooldown > 0) { return; }
        BinaryTileSyncMessage.sendToServer(getPos(), Unpooled.copyBoolean(true));
        requestCooldown = 20;
    }

    @Override public void receiveMessageFromClient(ByteBuf buf, EntityPlayerMP player) {
        ByteBuf message = Unpooled.copyLong(lastAcceptedAmount);
        BinaryTileSyncMessage.sendToPlayer(player, getPos(), message);
    }

    @Override public void receiveMessageFromServer(ByteBuf buf) { lastAcceptedAmount = buf.readLong(); }

    @Override public boolean useNixieFont(@Nonnull EntityPlayer player, @Nonnull RayTraceResult mop) { return false; }
}
