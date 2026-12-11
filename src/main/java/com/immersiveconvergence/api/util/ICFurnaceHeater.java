package com.immersiveconvergence.api.util;

import net.minecraft.block.BlockFurnace;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;

public final class ICFurnaceHeater {
    public static final int FULL_HEAT = 200;
    private static final int HEAT_ATTEMPT = 4;
    private static final Map<Item, Map<Integer, ItemStack>> SMELTING_MEMO = new HashMap<>();
    private static long smeltingMemoAt = -1;
    private static int smeltingMemoSize = -1;

    private ICFurnaceHeater() {}

    public static int heat(TileEntityFurnace furnace, int available, boolean redstone, int heatCost, int speedupCost) {
        boolean canCook = canCook(furnace);
        if (!canCook && !redstone) { return 0; }
        int consumed = 0;
        int burnTime = furnace.getField(0);
        if (burnTime < FULL_HEAT) {
            int heat = Math.min(available, HEAT_ATTEMPT * heatCost) / heatCost;
            if (heat > 0) {
                boolean burning = furnace.isBurning();
                furnace.setField(0, burnTime + heat);
                consumed = heat * heatCost;
                if (!burning) { light(furnace); }
            }
        }
        if (canCook && furnace.getField(0) >= FULL_HEAT && furnace.getField(2) < FULL_HEAT - 1 && available - consumed > speedupCost) {
            consumed += speedupCost;
            furnace.setField(2, furnace.getField(2) + 1);
        }
        return consumed;
    }

    public static boolean canCook(TileEntityFurnace furnace) {
        ItemStack input = furnace.getStackInSlot(0);
        if (input.isEmpty()) { return false; }
        ItemStack output = smeltingResult(input, furnace.getWorld().getTotalWorldTime());
        if (output.isEmpty()) { return false; }
        ItemStack existing = furnace.getStackInSlot(2);
        if (existing.isEmpty()) { return true; }
        int count = existing.getCount() + output.getCount();
        return existing.isItemEqual(output) && count <= furnace.getInventoryStackLimit() && count <= output.getMaxStackSize();
    }

    private static ItemStack smeltingResult(ItemStack input, long now) {
        int size = FurnaceRecipes.instance().getSmeltingList().size();
        if (now >= smeltingMemoAt + ICUtils.RECIPE_MEMO_TICKS || now < smeltingMemoAt || size != smeltingMemoSize) {
            SMELTING_MEMO.clear();
            smeltingMemoAt = now;
            smeltingMemoSize = size;
        }
        return SMELTING_MEMO.computeIfAbsent(input.getItem(), item -> new HashMap<>()).computeIfAbsent(input.getMetadata(), meta -> FurnaceRecipes.instance().getSmeltingResult(input));
    }

    private static void light(TileEntityFurnace furnace) {
        World world = furnace.getWorld();
        BlockPos at = furnace.getPos();
        if (furnace.getBlockType() == Blocks.FURNACE) { BlockFurnace.setState(true, world, at); }
        NBTTagCompound nbt = furnace.writeToNBT(new NBTTagCompound());
        nbt.setBoolean("active", true);
        nbt.setBoolean("Active", true);
        furnace.readFromNBT(nbt);
        IBlockState state = world.getBlockState(at);
        world.notifyBlockUpdate(at, state, state, 3);
    }
}
