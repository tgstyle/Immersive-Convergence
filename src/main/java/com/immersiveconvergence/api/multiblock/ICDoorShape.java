package com.immersiveconvergence.api.multiblock;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused") public final class ICDoorShape {
    private ICDoorShape() {}

    public static boolean swungCell(boolean formed, BlockPos doorCell, BlockPos cell, BooleanSupplier open) { return formed && doorCell.equals(cell) && open.getAsBoolean(); }

    public static List<AxisAlignedBB> swung(List<AxisAlignedBB> base, List<AxisAlignedBB> door, double pivotX, double pivotZ) {
        List<AxisAlignedBB> swung = new ArrayList<>(base);
        for (AxisAlignedBB box : door) { swung.add(swing(box, pivotX, pivotZ)); }
        return swung;
    }

    public static AxisAlignedBB swing(AxisAlignedBB box, double pivotX, double pivotZ) {
        return new AxisAlignedBB(pivotX - (box.maxZ - pivotZ), box.minY, pivotZ + (box.minX - pivotX), pivotX - (box.minZ - pivotZ), box.maxY, pivotZ + (box.maxX - pivotX));
    }
}
