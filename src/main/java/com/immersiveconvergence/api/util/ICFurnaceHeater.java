package com.immersiveconvergence.api.util;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashMap;
import java.util.Map;

public final class ICFurnaceHeater {
    public static final int FULL_HEAT = 200;
    private static final int HEAT_ATTEMPT = 4;
    private static final Map<Item, ItemStack> SMELTING_MEMO = new HashMap<>();
    private static long smeltingMemoAt = -1;
    private static RecipeManager smeltingMemoManager;

    private ICFurnaceHeater() {}

    public static int heat(FurnaceBlockEntity furnace, int available, boolean redstone, int heatCost, int speedupCost) {
        boolean canCook = canCook(furnace);
        if (!canCook && !redstone) { return 0; }
        int consumed = 0;
        if (furnace.litTime < FULL_HEAT) {
            int heat = Math.min(available, HEAT_ATTEMPT * heatCost) / heatCost;
            if (heat > 0) {
                furnace.litTime += heat;
                consumed = heat * heatCost;
                light(furnace);
            }
        }
        if (canCook && furnace.litTime >= FULL_HEAT && furnace.cookingProgress < FULL_HEAT - 1 && available - consumed > speedupCost) {
            consumed += speedupCost;
            furnace.cookingProgress++;
        }
        return consumed;
    }

    public static boolean canCook(FurnaceBlockEntity furnace) {
        Level world = furnace.getLevel();
        ItemStack input = furnace.getItem(0);
        if (world == null || input.isEmpty()) { return false; }
        ItemStack output = smeltingResult(world, input);
        if (output.isEmpty()) { return false; }
        ItemStack existing = furnace.getItem(2);
        if (existing.isEmpty()) { return true; }
        int count = existing.getCount() + output.getCount();
        return ItemStack.isSameItem(existing, output) && count <= furnace.getMaxStackSize() && count <= output.getMaxStackSize();
    }

    private static ItemStack smeltingResult(Level world, ItemStack input) {
        if (world.isClientSide() || !input.isComponentsPatchEmpty()) { return smeltingLookup(world, input); }
        long now = world.getGameTime();
        RecipeManager manager = world.getRecipeManager();
        if (now >= smeltingMemoAt + ICUtils.RECIPE_MEMO_TICKS || now < smeltingMemoAt || manager != smeltingMemoManager) {
            SMELTING_MEMO.clear();
            smeltingMemoAt = now;
            smeltingMemoManager = manager;
        }
        return SMELTING_MEMO.computeIfAbsent(input.getItem(), item -> smeltingLookup(world, input));
    }

    private static ItemStack smeltingLookup(Level world, ItemStack input) { return world.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), world).map(holder -> holder.value().getResultItem(world.registryAccess())).orElse(ItemStack.EMPTY); }

    private static void light(FurnaceBlockEntity furnace) {
        Level world = furnace.getLevel();
        BlockState state = furnace.getBlockState();
        if (world != null && !state.getValue(AbstractFurnaceBlock.LIT)) { world.setBlock(furnace.getBlockPos(), state.setValue(AbstractFurnaceBlock.LIT, true), Block.UPDATE_ALL); }
    }
}
