package com.immersiveconvergence.common.blocks.metal.barrel.logic;

import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.registration.ICBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Objects;

public class BarrelMetalBlockEntity extends BarrelSteelBlockEntity {
    public BarrelMetalBlockEntity(BlockPos pos, BlockState state) { super(Objects.requireNonNull(ICBlockEntities.BARREL_METAL).get(), pos, state, ICCommonConfig.barrelMetalTankSize); }

    @Override protected int transferSpeed() { return ICCommonConfig.barrelMetalTransferSpeed; }
}
