package com.immersiveconvergence.api.util;

import com.immersiveconvergence.api.multiblock.util.CapabilityReference;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;

public class ICItemUtils {
    public static boolean overflows(ItemStack target, ItemStack added) { return !target.isEmpty() && (!ItemHandlerHelper.canItemStacksStack(target, added) || target.getCount() + added.getCount() > target.getMaxStackSize()); }

    public static void place(IItemHandlerModifiable inv, int slot, ItemStack target, ItemStack added) {
        if (target.isEmpty()) { inv.setStackInSlot(slot, added); }
        else {
            target.grow(added.getCount());
            inv.setStackInSlot(slot, target);
        }
    }

    public static void eject(IItemHandlerModifiable inv, CapabilityReference<IItemHandler> target, int... slots) {
        for (int slot : slots) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (!stack.isEmpty()) { inv.setStackInSlot(slot, insertStackIntoInventory(target, stack, false)); }
        }
    }

    public static void merge(IItemHandlerModifiable inv, int slot, ItemStack added) {
        ItemStack target = inv.getStackInSlot(slot);
        if (!overflows(target, added)) { place(inv, slot, target, added); }
    }


    public static ItemStack insertStackIntoInventory(CapabilityReference<IItemHandler> to, ItemStack stack, boolean simulate) { return insertStackIntoInventory(to.getNullable(), stack, simulate); }

    public static ItemStack insertStackIntoInventory(IItemHandler handler, ItemStack stack, boolean simulate) {
        if (handler == null || stack.isEmpty()) { return stack; }
        return ItemHandlerHelper.insertItem(handler, stack.copy(), simulate);
    }

    public static boolean heldRefused(IItemHandler input, Player player, ItemStack held) {
        ItemStack remaining = input.insertItem(0, held, false);
        int accepted = held.getCount() - remaining.getCount();
        if (accepted > 0 && !player.getAbilities().instabuild) { held.shrink(accepted); }
        return accepted <= 0;
    }

    public static void giveBack(Player player, InteractionHand hand, ItemStack stack) { ItemHandlerHelper.giveItemToPlayer(player, stack, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1); }
}
