package com.immersiveconvergence.api.multiblock;

import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockBEHelper;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;
import java.util.function.Predicate;
import java.util.function.Supplier;

@SuppressWarnings("unused") public final class ICDoorShape {
    private static final double PANEL_TOLERANCE = 0.001D;

    private ICDoorShape() {}

    public static <S> VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed, BlockPos doorCell, Class<S> stateType, Predicate<S> open, Supplier<VoxelShape> swung) {
        VoxelShape shape = openShape(be, doorCell, stateType, open, swung);
        return shape == null ? closed : shape;
    }

    public static <S> VoxelShape withPanel(@Nullable BlockEntity be, VoxelShape closed, BlockPos hingeCell, Class<S> stateType, Predicate<S> open, Supplier<VoxelShape> panel) {
        VoxelShape shape = openShape(be, hingeCell, stateType, open, panel);
        return shape == null ? closed : Shapes.or(closed, shape);
    }

    public static boolean onPanel(IMultiblockContext<?> ctx, BlockHitResult hit, AABB panel) {
        Vec3 local = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
        for (AABB box : ctx.getLevel().getOrientation().transformRelativeShape(Shapes.create(panel)).toAabbs()) {
            if (box.inflate(PANEL_TOLERANCE).contains(local)) { return true; }
        }
        return false;
    }

    @Nullable private static <S> VoxelShape openShape(@Nullable BlockEntity be, BlockPos cell, Class<S> stateType, Predicate<S> open, Supplier<VoxelShape> shape) {
        if (!(be instanceof IMultiblockBE<?> multiblockBE)) { return null; }
        IMultiblockBEHelper<?> helper = multiblockBE.getHelper();
        if (!cell.equals(helper.getPositionInMB())) { return null; }
        IMultiblockContext<?> ctx = helper.getContext();
        if (ctx == null || !stateType.isInstance(ctx.getState()) || !open.test(stateType.cast(ctx.getState()))) { return null; }
        return ctx.getLevel().getOrientation().transformRelativeShape(shape.get());
    }

    public static VoxelShape swung(VoxelShape base, Iterable<AABB> door, double pivotX, double pivotZ) {
        VoxelShape swung = base;
        for (AABB box : door) { swung = Shapes.or(swung, Shapes.create(swing(box, pivotX, pivotZ))); }
        return swung;
    }

    public static AABB swing(AABB box, double pivotX, double pivotZ) { return new AABB(pivotX - (box.maxZ - pivotZ), box.minY, pivotZ + (box.minX - pivotX), pivotX - (box.minZ - pivotZ), box.maxY, pivotZ + (box.maxX - pivotX)); }
}
