package com.immersiveconvergence.api.fluid;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;

import javax.annotation.Nullable;

public final class ICFluidBlocks {
    private ICFluidBlocks() {}

    @Nullable public static Fluid fluidAt(World world, BlockPos pos) { return world.isBlockLoaded(pos) ? FluidRegistry.lookupFluidForBlock(world.getBlockState(pos).getBlock()) : null; }

    @Nullable public static FluidStack drain(World world, BlockPos pos, boolean doDrain) {
        if (!world.isBlockLoaded(pos)) { return null; }
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        Fluid fluid = FluidRegistry.lookupFluidForBlock(block);
        if (fluid == null) { return null; }
        if (block instanceof IFluidBlock) { return ((IFluidBlock)block).canDrain(world, pos) ? ((IFluidBlock)block).drain(world, pos, doDrain) : null; }
        if (block.getMetaFromState(state) != 0) { return null; }
        if (doDrain) { world.setBlockToAir(pos); }
        return new FluidStack(fluid, Fluid.BUCKET_VOLUME);
    }

    public static void take(World world, BlockPos pos, IBlockState replacement) {
        Block block = world.getBlockState(pos).getBlock();
        if (block instanceof IFluidBlock) { ((IFluidBlock)block).drain(world, pos, true); }
        world.setBlockState(pos, replacement);
    }

    public static int adjacentSources(World world, BlockPos pos, Fluid fluid) {
        int count = 0;
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            FluidStack neighbor = drain(world, pos.offset(side), false);
            if (neighbor != null && neighbor.getFluid() == fluid) { count++; }
        }
        return count;
    }
}
