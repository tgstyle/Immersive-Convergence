package com.immersiveconvergence.common.blocks.metal.barrel.logic;

import com.immersiveconvergence.api.block.Enums.IOSideConfig;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelSteelBlock;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.registration.ICBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.Objects;
import javax.annotation.Nonnull;

public class BarrelSteelBlockEntity extends BarrelCommonBlockEntity {
    public BarrelSteelBlockEntity(BlockPos pos, BlockState state) { this(Objects.requireNonNull(ICBlockEntities.BARREL_STEEL).get(), pos, state, ICCommonConfig.barrelSteelTankSize); }

    protected BarrelSteelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int tankSize) { super(type, pos, state, tankSize); }

    @Override protected int transferSpeed() { return ICCommonConfig.barrelSteelTransferSpeed; }

    @Override protected boolean isFluidValid(@Nonnull FluidStack fluid) { return !fluid.isEmpty(); }

    @Override protected boolean canConfigureSide(Direction side) { return true; }

    @Override protected void updateState() {
        if (level == null || level.isClientSide) { return; }
        BlockState current = getBlockState();
        BlockState newState = current.setValue(BarrelSteelBlock.TOP_CONFIG, sideConfig.getOrDefault(Direction.UP, IOSideConfig.INPUT)).setValue(BarrelSteelBlock.BOTTOM_CONFIG, sideConfig.getOrDefault(Direction.DOWN, IOSideConfig.OUTPUT));
        if (!current.equals(newState)) { level.setBlock(getBlockPos(), newState, 3); }
    }
}
