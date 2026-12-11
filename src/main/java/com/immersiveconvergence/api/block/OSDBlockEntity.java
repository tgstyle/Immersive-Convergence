package com.immersiveconvergence.api.block;

import com.immersiveconvergence.api.network.MessageOSDRequest;
import com.immersiveconvergence.core.network.PacketHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.text.DecimalFormat;
import javax.annotation.Nonnull;

public abstract class OSDBlockEntity extends BaseBlockEntity implements IServerTickableBE, IClientTickableBE, BlockInterfaces.IBlockOverlayText {
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,##0.###");
    public long acceptedAmount = 0;
    public long lastAcceptedAmount = 0;
    public int secondCounter = 0;
    public int requestCooldown = 0;

    protected OSDBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }

    @Override public void readCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) { lastAcceptedAmount = nbt.getLong("lastAcceptedAmount"); }

    @Override public void writeCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) { nbt.putLong("lastAcceptedAmount", lastAcceptedAmount); }

    @Override public void tickServer() {
        if (++secondCounter < 20) { return; }
        secondCounter = 0;
        long amount = acceptedAmount;
        acceptedAmount = 0;
        if (amount == lastAcceptedAmount) { return; }
        lastAcceptedAmount = amount;
        markChunkDirty();
        markContainingBlockForUpdate(null);
    }

    @Override public void tickClient() { if (requestCooldown > 0) { requestCooldown--; } }

    protected boolean perTick() { return false; }

    protected String formattedAmount() { return NUMBER_FORMAT.format(perTick() ? lastAcceptedAmount / 20.0 : lastAcceptedAmount); }

    protected void requestOverlaySync() {
        if (level == null || !level.isClientSide || requestCooldown > 0) { return; }
        PacketHandler.sendToServer(new MessageOSDRequest(worldPosition));
        requestCooldown = 20;
    }

    public CompoundTag osdSyncTag() {
        CompoundTag tag = new CompoundTag();
        writeCustomNBT(tag, true);
        return tag;
    }

    public void receiveOSDSync(CompoundTag tag) { readCustomNBT(tag, true); }
}
