package com.immersiveconvergence.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

public class ConstrainedItemHandler implements IItemHandlerModifiable, Iterable<ItemStack> {
    private final RawHandler rawHandler;
    private final List<IOConstraint> slotConstraints;

    public ConstrainedItemHandler(List<IOConstraint> slotConstraints, Runnable onChanged) {
        this.rawHandler = new RawHandler(NonNullList.withSize(slotConstraints.size(), ItemStack.EMPTY), false, onChanged);
        this.slotConstraints = slotConstraints;
    }

    public ConstrainedItemHandler(NonNullList<ItemStack> stacks, List<IOConstraint> slotConstraints, Runnable onChanged) {
        this.rawHandler = new RawHandler(stacks, true, onChanged);
        this.slotConstraints = slotConstraints;
    }

    @Override public int getSlots() { return rawHandler.getSlots(); }

    @Override @Nonnull public ItemStack getStackInSlot(int slot) { return rawHandler.getStackInSlot(slot); }

    @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (slot >= this.slotConstraints.size()) { return stack; }
        boolean allowInsert = this.slotConstraints.get(slot).allowInsert.test(stack);
        if (!allowInsert) { return stack; }
        ItemStack current = getStackInSlot(slot);
        if (!current.isEmpty()) { if (!ItemStack.isSameItemSameComponents(current, stack)) { return stack; } }
        ItemStack result = rawHandler.insertItem(slot, stack, simulate);
        if (!simulate) {
            ItemStack after = getStackInSlot(slot);
            if (after.getCount() > getSlotLimit(slot)) {
                after.setCount(getSlotLimit(slot));
                rawHandler.setStackInSlot(slot, after);
            }
        }
        return result;
    }

    @Override @Nonnull public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot >= this.slotConstraints.size() || !this.slotConstraints.get(slot).allowExtract()) { return ItemStack.EMPTY; }
        return rawHandler.extractItem(slot, amount, simulate);
    }

    @Override public int getSlotLimit(int slot) { return rawHandler.getSlotLimit(slot); }

    @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        if (slot >= this.slotConstraints.size()) { return false; }
        return this.slotConstraints.get(slot).allowInsert.test(stack);
    }

    public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
        ItemStack toSet = stack.copy();
        toSet.setCount(Math.min(toSet.getCount(), getSlotLimit(slot)));
        rawHandler.setStackInSlot(slot, toSet);
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) { return rawHandler.serializeNBT(provider); }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) { rawHandler.deserializeNBT(provider, nbt); }

    @SuppressWarnings("unused") public ListTag saveItems(HolderLookup.Provider provider) {
        NonNullList<ItemStack> slots = rawHandler.list();
        ListTag list = new ListTag();
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty()) { continue; }
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte) i);
            list.add(stack.save(provider, itemTag));
        }
        return list;
    }

    @SuppressWarnings("unused") public void loadItems(HolderLookup.Provider provider, ListTag items) {
        NonNullList<ItemStack> slots = rawHandler.list();
        slots.clear();
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < slots.size()) { slots.set(slot, ItemStack.parseOptional(provider, itemTag)); }
        }
    }

    public ItemStackHandler getRawHandler() { return rawHandler; }

    @Nonnull @Override public Iterator<ItemStack> iterator() {
        return new Iterator<>() {
            private int slot = 0;

            @Override public boolean hasNext() { return slot < getSlots(); }

            @Override public ItemStack next() {
                final ItemStack next = getStackInSlot(slot);
                ++slot;
                return next;
            }
        };
    }

    private static final class RawHandler extends ItemStackHandler {
        private final boolean keepsList;
        private final Runnable onChanged;

        private RawHandler(NonNullList<ItemStack> list, boolean keepsList, Runnable onChanged) {
            super(list);
            this.keepsList = keepsList;
            this.onChanged = onChanged;
        }

        private NonNullList<ItemStack> list() { return stacks; }

        @Override public void setSize(int size) {
            if (keepsList) { stacks.clear(); }
            else { super.setSize(size); }
        }

        @Override protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            onChanged.run();
        }
    }

    public record IOConstraint(boolean allowExtract, Predicate<ItemStack> allowInsert) {
        public static final IOConstraint INPUT = input($ -> true);
        public static final IOConstraint OUTPUT = new IOConstraint(true, $ -> false);
        public static final IOConstraint FLUID_INPUT = IOConstraint.input(ICFluidUtils::isFluidRelatedItemStack);

        public static IOConstraint input(Predicate<ItemStack> allow) { return new IOConstraint(true, allow); }

        public boolean allowExtract() { return allowExtract; }
    }
}
