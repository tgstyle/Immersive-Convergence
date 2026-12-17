package com.immersiveconvergence.api.energy;

import com.immersiveconvergence.api.capability.IHeatConsumer;
import com.immersiveconvergence.api.multiblock.util.CapabilityReference;

public class HeatUtils {
    public static boolean hasWater(CapabilityReference<IHeatConsumer> boilerInput) {
        if (boilerInput == null) { return false; }
        IHeatConsumer consumer = boilerInput.getNullable();
        return consumer != null && consumer.getFluidAmount() > 0;
    }
}
