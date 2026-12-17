package com.immersiveconvergence.api.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import java.util.function.Supplier;

public class ICItemUtils {
    public static boolean overflows(ItemStack target, ItemStack added) { return !target.isEmpty() && (!ItemStack.isSameItemSameComponents(target, added) || target.getCount() + added.getCount() > target.getMaxStackSize()); }

    public static void place(IItemHandlerModifiable inv, int slot, ItemStack target, ItemStack added) {
        if (target.isEmpty()) { inv.setStackInSlot(slot, added); }
        else {
            target.grow(added.getCount());
            inv.setStackInSlot(slot, target);
        }
    }

    public static void eject(IItemHandlerModifiable inv, Supplier<IItemHandler> target, int... slots) {
        for (int slot : slots) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (!stack.isEmpty()) { inv.setStackInSlot(slot, insertStackIntoInventory(target, stack, false)); }
        }
    }

    public static boolean merge(IItemHandlerModifiable inv, int slot, ItemStack added) {
        ItemStack target = inv.getStackInSlot(slot);
        if (overflows(target, added)) { return false; }
        place(inv, slot, target, added);
        return true;
    }

    public static ItemStack insertStackIntoInventory(Supplier<IItemHandler> ref, ItemStack stack, boolean simulate) { return insertStackIntoInventory(ref.get(), stack, simulate); }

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
