package com.immersiveconvergence.api.fluid;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

import javax.annotation.Nonnull;
import java.util.Random;

public class ICBlockFluid extends BlockFluidClassic {
    public final String name;
    private int flammability;
    private int fireSpread;

    public ICBlockFluid(Fluid fluid, Material material, String modid, String name) {
        super(fluid, material);
        this.name = name;
        setTranslationKey(modid + "." + name);
    }

    public ICBlockFluid setFlammability(int flammability, int fireSpread) {
        this.flammability = flammability;
        this.fireSpread = fireSpread;
        return this;
    }

    @Override public void updateTick(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull Random rand) {
        if (!world.isRemote && getFluid().isGaseous()) {
            if (isSourceBlock(world, pos)) {
                super.updateTick(world, pos, state, rand);
                if (world.getBlockState(pos).getBlock() == this) { world.setBlockToAir(pos); }
            }
            else { world.setBlockToAir(pos); }
            return;
        }
        super.updateTick(world, pos, state, rand);
    }

    @Override public int getFlammability(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) { return flammability; }

    @Override public int getFireSpreadSpeed(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) { return fireSpread; }

    @Override public boolean isFlammable(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) { return flammability > 0; }
}
