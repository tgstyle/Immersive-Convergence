package com.immersiveconvergence.common.blocks.metal.barrel;

import com.immersiveconvergence.common.blocks.metal.logic.BarrelSteelBlockEntity;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BarrelMetalBlock extends BarrelSteelBlock {
    public BarrelMetalBlock(BiFunction<BlockPos, BlockState, BarrelSteelBlockEntity> makeEntity, BlockBehaviour.Properties blockProps) { super(makeEntity, blockProps); }
}
