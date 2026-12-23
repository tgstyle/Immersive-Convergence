package com.immersiveconvergence.api.multiblock;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;

@SuppressWarnings("unused") public final class ICDoor {
    public static final int TICKS = 10;
    public static final float ANGLE = -90.0F;
    private boolean open;
    private long time;

    public boolean isOpen() { return open; }

    public void set(boolean open, long time) {
        this.open = open;
        this.time = time;
    }

    public void write(NBTTagCompound nbt) {
        nbt.setBoolean("doorOpen", open);
        nbt.setLong("doorTime", time);
    }

    public void read(NBTTagCompound nbt) {
        open = nbt.getBoolean("doorOpen");
        time = nbt.getLong("doorTime");
    }

    public float angle(long now, float partialTicks) {
        float t = MathHelper.clamp(((now - time) + partialTicks) / TICKS, 0.0F, 1.0F);
        float eased = t * t * (3.0F - 2.0F * t);
        return ANGLE * (open ? eased : 1.0F - eased);
    }
}
