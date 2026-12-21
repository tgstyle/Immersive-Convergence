package com.immersiveconvergence.core.proxy;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

public class CommonProxy {
    public static void modConstruction() { ICLib.IC_LOGGER.info("Registering IC API!"); }

    public boolean isShiftDown() { return false; }

    public boolean particlesVisible(Vec3 pos) { return false; }

    public float attenuated(Vec3 pos, double falloff, float volume) { return 0f; }

    public float linearFalloff(Vec3 pos, double range) { return 0f; }

    public void exhaust(Level level, BlockPos pos, Direction facing, float normSpeed, FluidStack fluid) {}

    public void exhaust(Level level, Vec3 smokePos, Direction facing, float normSpeed, FluidStack fluid, double speedScale, float sizeScale) {}

    public void boilerExhaust(Level level, BlockPos exhaust, boolean smoking) {}

    public void coloredSmoke(Level level, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b, float sizeScale) {}
}