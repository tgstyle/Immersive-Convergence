package com.immersiveconvergence.common.gui;

import com.immersiveconvergence.common.blocks.metal.logic.RotorCreativeBlockEntity;

import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class RotorCreativeMenu extends AbstractContainerMenu {
    public RotorCreativeBlockEntity tile;
    private int rpm;

    public RotorCreativeMenu(MenuType<?> type, int id, RotorCreativeBlockEntity tile) {
        super(type, id);
        this.tile = tile;
        addDataSlot(new DataSlot() {
            @Override public int get() { return tile.rpm; }
            @Override public void set(int value) { rpm = value; }
        });
    }

    public RotorCreativeMenu(MenuType<?> type, int id, Inventory inv, FriendlyByteBuf buffer) {
        super(type, id);
        BlockPos pos = buffer.readBlockPos();
        this.tile = (RotorCreativeBlockEntity)inv.player.level().getBlockEntity(pos);
        addDataSlot(new DataSlot() {
            @Override public int get() { return 0; }
            @Override public void set(int value) { rpm = value; }
        });
    }

    @Override public boolean stillValid(@Nonnull Player player) { return tile != null && tile.stillValid(player); }

    @Override @Nonnull public ItemStack quickMoveStack(@Nonnull Player player, int index) { return ItemStack.EMPTY; }

    public int getRpm() { return rpm; }
}
