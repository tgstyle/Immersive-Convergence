package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;
import com.immersiveconvergence.common.tileentities.TileEntityFluidPipeAlternative;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.energy.wires.IWireCoil;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.stone.BlockTypes_StoneDevices;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class IEIntegrationBridge {
    private IEIntegrationBridge() {}

    public static void addRenderCacheClearer(Runnable clearer) { IEApi.renderCacheClearers.add(clearer); }

    public static void clearRenderCaches() {
        for (Runnable clearer : IEApi.renderCacheClearers) { clearer.run(); }
    }

    public static void putManualInt(String key, int value) { Config.manual_int.put(key, value); }

    public static void refreshConfig(FMLPreInitializationEvent event) { Config.preInit(event); }

    public static Fluid creosote() { return IEContent.fluidCreosote; }

    public static ItemStack cokeOven() { return new ItemStack(IEContent.blockStoneDevice, 1, BlockTypes_StoneDevices.COKE_OVEN.getMeta()); }

    public static List<ICFurnaceRecipe> furnaceRecipes() {
        List<ICFurnaceRecipe> list = new ArrayList<>();
        for (AlloyRecipe recipe : AlloyRecipe.recipeList) { list.add(new ICFurnaceRecipe(input(recipe.input0), 1, input(recipe.input1), recipe.output, ItemStack.EMPTY, null)); }
        for (ArcFurnaceRecipe recipe : ArcFurnaceRecipe.recipeList) {
            if (recipe == null || recipe.input == null) { continue; }
            IngredientStack first = recipe.additives.length > 0 && recipe.additives[0] != null ? recipe.additives[0] : null;
            list.add(new ICFurnaceRecipe(input(recipe.input), recipe.additives.length, first == null ? null : input(first), recipe.output, recipe.slag, recipe.specialRecipeType));
        }
        return list;
    }

    private static ICFurnaceRecipe.Input input(IngredientStack ingredient) { return new ICFurnaceRecipe.Input(ingredient::matchesItemStack, new ArrayList<>(ingredient.getSizedStackList()), ingredient.getExampleStack(), ingredient.inputSize); }

    public static ItemStack preferredOre(String oreName) { return IEApi.getPreferredOreStack(oreName); }

    public static ItemStack cokeBlock() {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ICIntegration.MODID, "stone_decoration"));
        return block == null || block == Blocks.AIR ? ItemStack.EMPTY : new ItemStack(block, 1, 3);
    }

    public static boolean isWireCoil(ItemStack stack) { return stack.getItem() instanceof IWireCoil; }

    public static void forgetIndirectConnections(int dimension) { TileEntityFluidPipeAlternative.indirectConnections.remove(dimension); }

    public static void clearIndirectConnections() { TileEntityFluidPipeAlternative.indirectConnections.clear(); }
}
