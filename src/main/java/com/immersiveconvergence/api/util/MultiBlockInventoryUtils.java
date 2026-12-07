package com.immersiveconvergence.api.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import java.util.function.Consumer;

public class MultiBlockInventoryUtils {
    public static void dropItems(IItemHandlerModifiable inv, Consumer<ItemStack> drop) {
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            final ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty()) { continue; }
            drop.accept(stack.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    public static void dropInventory(Level level, BlockPos pos, IItemDropProvider provider) {
        provider.getDroppedItems().forEach(stack -> {
            if (!stack.isEmpty()) { level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack)); }
        });
    }
}
