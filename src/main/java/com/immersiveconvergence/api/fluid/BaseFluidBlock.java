package com.immersiveconvergence.api.fluid;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BaseFluidBlock extends LiquidBlock {
    private static FluidEntry entryStatic;
    private final FluidEntry entry;
    private int flammability;
    private int fireSpread;

    public BaseFluidBlock(FluidEntry entry, Properties props) {
        super(entry.getStillGetter(), Util.make(props, $ -> entryStatic = entry));
        this.entry = entry;
        entryStatic = null;
    }

    public BaseFluidBlock setFlammability(int flammability, int fireSpread) {
        this.flammability = flammability;
        this.fireSpread = fireSpread;
        return this;
    }

    @Override public boolean isFlammable(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull Direction face) { return flammability > 0; }

    @Override public int getFlammability(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull Direction face) { return flammability; }

    @Override public int getFireSpreadSpeed(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull Direction face) { return fireSpread; }

    @Override public void onCaughtFire(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nullable Direction direction, @Nullable LivingEntity igniter) {
        if (flammability > 0) { level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3); }
    }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        for (Property<?> p : (entry == null ? entryStatic : entry).properties()) { builder.add(p); }
    }

    @Override @Nonnull public FluidState getFluidState(@Nonnull BlockState state) {
        FluidState baseState = super.getFluidState(state);
        for (Property<?> prop : baseState.getProperties()) {
            if (state.hasProperty(prop)) { baseState = withCopiedValue(prop, baseState, state); }
        }
        return baseState;
    }

    public static <T extends StateHolder<?, T>, S extends Comparable<S>> T withCopiedValue(Property<S> prop, T oldState, StateHolder<?, ?> copyFrom) { return oldState.setValue(prop, copyFrom.getValue(prop)); }
}