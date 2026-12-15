package com.immersiveconvergence.api.block;

import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nonnull;

public class ICTileEntitySlab extends ICTileEntityBase {
    public static final int BOTTOM = 0;
    public static final int TOP = 1;
    public static final int DOUBLE = 2;
    private int slabType = BOTTOM;

    public int getSlabType() { return slabType; }

    public void setSlabType(int slabType) {
        this.slabType = slabType;
        if (world == null) { return; }
        markDirty();
        markContainingBlockForUpdate(null);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        slabType = nbt.getInteger("slabType");
        if (descPacket && world != null) { markContainingBlockForUpdate(null); }
    }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) { nbt.setInteger("slabType", slabType); }
}
