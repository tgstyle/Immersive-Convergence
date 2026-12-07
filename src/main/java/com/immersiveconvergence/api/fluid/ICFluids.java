package com.immersiveconvergence.api.fluid;

import com.immersiveconvergence.api.util.ICLogger;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class ICFluids {
    private ICFluids() {}

    public static Fluid register(Fluid fluid) {
        if (FluidRegistry.registerFluid(fluid)) {
            FluidRegistry.addBucketForFluid(fluid);
            return fluid;
        }
        ICLogger.info("A fluid named {} is already registered, using the existing one", fluid.getName());
        return FluidRegistry.getFluid(fluid.getName());
    }

    public static Fluid register(String modid, String name, int density, int viscosity, boolean gaseous) {
        ResourceLocation still = new ResourceLocation(modid, "blocks/fluid/" + name + "_still");
        ResourceLocation flowing = new ResourceLocation(modid, "blocks/fluid/" + name + "_flow");
        return register(new Fluid(name, still, flowing).setDensity(density).setViscosity(viscosity).setGaseous(gaseous));
    }
}
