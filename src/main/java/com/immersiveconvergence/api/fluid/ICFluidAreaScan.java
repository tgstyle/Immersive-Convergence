package com.immersiveconvergence.api.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class ICFluidAreaScan {
    public static final int CLOSED_MAX = 2048;
    public static final int STEPS = 64;
    private static final Direction[] SIDES = Direction.values();
    private final ArrayDeque<BlockPos> open = new ArrayDeque<>();
    private final List<BlockPos> closed = new ArrayList<>();
    private final Set<BlockPos> done = new LinkedHashSet<>();
    private final Set<BlockPos> queued = new HashSet<>();
    @Nullable private Fluid fluid;

    public void clear() {
        open.clear();
        closed.clear();
        done.clear();
        queued.clear();
    }

    public void reset() {
        clear();
        fluid = null;
    }

    public void seed(BlockPos start) {
        if (!done.contains(start) && queued.add(start)) { open.addLast(start); }
    }

    public boolean scanning() { return closed.size() < CLOSED_MAX && !open.isEmpty(); }

    public void step(Level level, Predicate<Fluid> pumpable) {
        int steps = 0;
        while (steps++ < STEPS && scanning()) {
            BlockPos next = open.pollFirst();
            if (next == null) { break; }
            queued.remove(next);
            Fluid here = ICFluidBlocks.fluidAt(level, next);
            done.add(next);
            if (!accepts(here, pumpable)) { continue; }
            fluid = here;
            if (!ICFluidBlocks.source(level, next).isEmpty()) { closed.add(next); }
            for (Direction side : SIDES) {
                BlockPos around = next.relative(side);
                if (!done.contains(around) && !queued.contains(around) && accepts(ICFluidBlocks.fluidAt(level, around), pumpable)) {
                    queued.add(around);
                    open.addLast(around);
                }
            }
        }
    }

    @Nullable public BlockPos target() { return closed.isEmpty() ? null : closed.get(closed.size() - 1); }

    public void dropTarget() { closed.remove(closed.size() - 1); }

    @Nullable public Fluid fluid() { return fluid; }

    private boolean accepts(@Nullable Fluid candidate, Predicate<Fluid> pumpable) { return candidate != null && pumpable.test(candidate) && (fluid == null || candidate == fluid); }
}
