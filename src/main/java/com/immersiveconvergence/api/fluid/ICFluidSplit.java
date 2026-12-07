package com.immersiveconvergence.api.fluid;

import com.immersiveconvergence.api.util.ICFluidUtils;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.Arrays;
import java.util.function.IntBinaryOperator;

public final class ICFluidSplit {
    private final IFluidHandler[] handlers;
    private final boolean[] pipes;
    private final int[] accept;
    private final int[] given;
    private int total;

    public ICFluidSplit(IFluidHandler[] handlers, boolean[] pipes) {
        this.handlers = handlers;
        this.pipes = pipes;
        this.accept = new int[handlers.length];
        this.given = new int[handlers.length];
    }

    public void reset() {
        Arrays.fill(accept, 0);
        Arrays.fill(given, 0);
        total = 0;
    }

    public void offer(int index, int taken) {
        if (taken <= 0) { return; }
        accept[index] = taken;
        total += taken;
    }

    public int total() { return total; }

    public void spread(int amount) {
        int left = Math.min(amount, total);
        while (left > 0) {
            int active = 0;
            for (int i = 0; i < accept.length; i++) { if (accept[i] > given[i]) { active++; } }
            if (active == 0) { return; }
            int per = left / active;
            int rem = left % active;
            for (int i = 0; i < accept.length && left > 0; i++) {
                int room = accept[i] - given[i];
                if (room <= 0) { continue; }
                int offer = per + (rem > 0 ? 1 : 0);
                if (rem > 0) { rem--; }
                int part = Math.min(Math.min(room, offer), left);
                given[i] += part;
                left -= part;
            }
        }
    }

    public int serve(int amount, int first) {
        int left = Math.min(amount, total);
        int begin = Math.max(first, 0);
        int head = -1;
        for (int k = 0; k < handlers.length && left > 0; k++) {
            int i = (begin + k) % handlers.length;
            int part = Math.min(accept[i], left);
            if (part <= 0) { continue; }
            if (head < 0) { head = i; }
            given[i] = part;
            left -= part;
        }
        return head;
    }

    public int commit(FluidStack resource) {
        int filled = 0;
        for (int i = 0; i < handlers.length; i++) { if (given[i] > 0) { filled += handlers[i].fill(ICFluidUtils.copyFluidStackWithAmount(resource, given[i], !pipes[i]), FluidAction.EXECUTE); } }
        return filled;
    }

    public static int byRoom(int amount, int[] room, int size, IntBinaryOperator push) {
        long sum = 0;
        int last = -1;
        for (int i = 0; i < size; i++) {
            if (room[i] > 0) {
                sum += room[i];
                last = i;
            }
        }
        int left = amount;
        int moved = 0;
        for (int i = 0; i < size && left > 0 && sum > 0; i++) {
            if (room[i] <= 0) { continue; }
            int share = i == last ? left : Math.min(left, (int)(amount * (long)room[i] / sum));
            int filled = push.applyAsInt(i, share);
            moved += filled;
            left -= filled;
        }
        return moved;
    }

    public static FluidStack shipment(FluidStack source, int amount, boolean pressurized) {
        FluidStack copy = ICFluidUtils.copyFluidStackWithAmount(source, amount, true);
        if (pressurized) { IICFluidPipe.markPressurized(copy); }
        return copy;
    }
}
