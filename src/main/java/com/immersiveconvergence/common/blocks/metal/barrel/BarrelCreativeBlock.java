package com.immersiveconvergence.common.blocks.metal.barrel;

import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelCreativeBlockEntity;

import com.immersiveconvergence.api.block.ModEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.BiFunction;

public class BarrelCreativeBlock extends ModEntityBlock<BarrelCreativeBlockEntity> {
    public BarrelCreativeBlock(BiFunction<BlockPos, BlockState, BarrelCreativeBlockEntity> makeEntity, Properties blockProps) { super(makeEntity, blockProps); }
}
