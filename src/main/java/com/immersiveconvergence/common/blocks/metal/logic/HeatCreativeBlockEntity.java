package com.immersiveconvergence.common.blocks.metal.logic;

import com.immersiveconvergence.api.capability.HeatCapabilities;
import com.immersiveconvergence.api.capability.IHeatProvider;
import com.immersiveconvergence.api.block.BaseBlockEntity;
import com.immersiveconvergence.core.registration.ICBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

public class HeatCreativeBlockEntity extends BaseBlockEntity {
    private final Provider heatProvider = new Provider();

    public HeatCreativeBlockEntity(BlockPos pos, BlockState state) { super(ICBlockEntities.HEAT_CREATIVE.get(), pos, state); }

    public IHeatProvider getHeatProvider() { return heatProvider; }

    private static class Provider implements IHeatProvider {
        @Override public double getHeatLevel() { return HeatCapabilities.maxHeat(); }
    }

    @Override public void readCustomNBT(CompoundTag nbt, boolean descPacket) {}

    @Override public void writeCustomNBT(CompoundTag nbt, boolean descPacket) {}
}
