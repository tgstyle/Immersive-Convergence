package com.immersiveconvergence.api.multiblock;

import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nonnull;

public class MultiblockPartBlockNonMirrorActive<S extends IMultiblockState> extends MultiblockPartBlockNonMirror<S> {
    public static final Property<Boolean> ACTIVE = ModProperties.ACTIVE;
    private final BiFunction<BlockEntity, VoxelShape, VoxelShape> selection;

    public MultiblockPartBlockNonMirrorActive(BlockBehaviour.Properties properties, MultiblockRegistration<S> registration, BiFunction<BlockEntity, VoxelShape, VoxelShape> selection) {
        super(properties, registration);
        this.selection = selection;
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false));
    }

    public static void show(IMultiblockContext<?> ctx, BlockPos cell, boolean active) {
        Level level = ctx.getLevel().getRawLevel();
        BlockPos master = ctx.getLevel().toAbsolute(cell);
        BlockState shown = level.getBlockState(master);
        if (shown.hasProperty(ACTIVE) && shown.getValue(ACTIVE) != active) { level.setBlock(master, shown.setValue(ACTIVE, active), 3); }
    }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    @Nonnull @Override public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return selection.apply(level.getBlockEntity(pos), super.getShape(state, level, pos, context)); }
}
