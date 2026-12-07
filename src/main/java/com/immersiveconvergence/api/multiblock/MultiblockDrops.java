package com.immersiveconvergence.api.multiblock;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.ITileDrop;
import com.immersiveconvergence.api.util.IICInventory;
import com.immersiveconvergence.api.bridge.ICBridges;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public final class MultiblockDrops {

    private MultiblockDrops() {}

    @Nullable public static NonNullList<ItemStack> droppedItemsOf(@Nullable TileEntity tile) {
        if (tile instanceof IICInventory) {
            if (tile instanceof ITileDrop && ((ITileDrop)tile).preventInventoryDrop()) { return null; }
            return ((IICInventory)tile).getDroppedItems();
        }
        return tile != null && ICMods.immersiveEngineering() ? ICBridges.multiblock().droppedItemsOf(tile) : null;
    }

    public static void dropMasterInventory(World world, BlockPos pos, ICMultiblockPart tile) {
        if (tile.isPartUnformed()) { return; }
        NonNullList<ItemStack> dropped = droppedItemsOf(tile.getPartMaster());
        if (dropped == null) { return; }
        for (ItemStack s : dropped) {
            if (!s.isEmpty()) { world.spawnEntity(new EntityItem(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s.copy())); }
        }
    }

    public static void scatterMasterInventory(World world, BlockPos masterPos, @Nullable TileEntity master) {
        if (!(master instanceof IICInventory)) { return; }
        NonNullList<ItemStack> dropped = droppedItemsOf(master);
        if (dropped == null) { return; }
        for (ItemStack stack : dropped) {
            if (stack.isEmpty()) { continue; }
            EntityItem item = new EntityItem(world, masterPos.getX() + world.rand.nextFloat() * 0.8F + 0.1F, masterPos.getY() + world.rand.nextFloat() * 0.8F + 0.1F, masterPos.getZ() + world.rand.nextFloat() * 0.8F + 0.1F, stack.copy());
            item.motionX = world.rand.nextGaussian() * 0.05;
            item.motionY = world.rand.nextGaussian() * 0.05 + 0.2F;
            item.motionZ = world.rand.nextGaussian() * 0.05;
            world.spawnEntity(item);
        }
        NonNullList<ItemStack> inventory = ((IICInventory)master).getInventory();
        if (inventory != null) { inventory.clear(); }
    }
}
