package com.immersiveconvergence.api.util;

public final class ICMth {
    private ICMth() {}

    public static float remapRange(float inMin, float inMax, float outMin, float outMax, float value) { return outMin + ((value - inMin) / (inMax - inMin)) * (outMax - outMin); }
}
