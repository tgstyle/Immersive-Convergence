package com.immersiveconvergence.api.fluid;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class ICFluidAreaScan {
    public static final int CLOSED_MAX = 2048;
    public static final int STEPS = 64;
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

    public void restore(Collection<BlockPos> openIn, Collection<BlockPos> closedIn, Collection<BlockPos> doneIn, @Nullable Fluid fluidIn) {
        clear();
        open.addAll(openIn);
        queued.addAll(openIn);
        closed.addAll(closedIn);
        done.addAll(doneIn);
        fluid = fluidIn;
    }

    public void seed(BlockPos start) {
        if (!done.contains(start) && queued.add(start)) { open.addLast(start); }
    }

    public boolean scanning() { return closed.size() < CLOSED_MAX && !open.isEmpty(); }

    public boolean step(World world, Predicate<Fluid> pumpable) {
        int steps = 0;
        while (steps++ < STEPS && scanning()) {
            BlockPos next = open.pollFirst();
            if (next == null) { break; }
            queued.remove(next);
            Fluid here = ICFluidBlocks.fluidAt(world, next);
            done.add(next);
            if (!accepts(here, pumpable)) { continue; }
            fluid = here;
            if (ICFluidBlocks.drain(world, next, false) != null) { closed.add(next); }
            for (EnumFacing side : EnumFacing.VALUES) {
                BlockPos around = next.offset(side);
                if (!done.contains(around) && !queued.contains(around) && accepts(ICFluidBlocks.fluidAt(world, around), pumpable)) {
                    queued.add(around);
                    open.addLast(around);
                }
            }
        }
        return scanning();
    }

    @Nullable public BlockPos target() { return closed.isEmpty() ? null : closed.get(closed.size() - 1); }

    public void dropTarget() { closed.remove(closed.size() - 1); }

    @Nullable public Fluid fluid() { return fluid; }

    public Collection<BlockPos> open() { return Collections.unmodifiableCollection(open); }

    public List<BlockPos> closed() { return Collections.unmodifiableList(closed); }

    public Collection<BlockPos> done() { return Collections.unmodifiableCollection(done); }

    private boolean accepts(@Nullable Fluid candidate, Predicate<Fluid> pumpable) { return candidate != null && pumpable.test(candidate) && (fluid == null || candidate == fluid); }
}
