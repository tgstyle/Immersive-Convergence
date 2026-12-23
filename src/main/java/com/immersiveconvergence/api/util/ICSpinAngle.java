package com.immersiveconvergence.api.util;

@SuppressWarnings("unused") public final class ICSpinAngle {
    private final double degreesPerTick;
    private float angle;
    private double stamp = Double.NaN;

    public ICSpinAngle(double degreesPerTick) { this.degreesPerTick = degreesPerTick; }

    public float advance(double time, boolean spinning) {
        if (!Double.isNaN(stamp) && spinning) { angle = (float)((angle + Math.max(0.0D, time - stamp) * degreesPerTick) % 360.0D); }
        stamp = time;
        return angle;
    }
}
