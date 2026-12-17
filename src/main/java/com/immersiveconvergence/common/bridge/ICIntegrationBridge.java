package com.immersiveconvergence.common.bridge;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.IICIntegrationBridge;
import com.immersiveconvergence.api.crafting.ICCokeOvenRecipe;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;
import com.immersiveconvergence.api.crafting.ICRecipeType;
import com.immersiveconvergence.client.integration.immersiveengineering.IEManualBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IECokeOvenBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEFluidPipeBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEFurnaceBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEHeaterBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IERecipeBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IESideToggle;
import com.immersiveconvergence.core.integration.immersiveengineering.IEWireBridge;

import blusunrize.immersiveengineering.api.IEApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class ICIntegrationBridge implements IICIntegrationBridge {
    @Override public void addRenderCacheClearer(@Nonnull Runnable clearer) { IEApi.renderCacheClearers.add(clearer); }

    @Override public boolean isWireCoil(@Nonnull ItemStack stack) { return IEWireBridge.isWireCoil(stack); }

    @Override public void openManual(@Nullable String bookId, @Nullable String entry, @Nullable String anchor) { IEManualBridge.open(bookId, entry, anchor); }

    @Override @Nonnull public List<ICCokeOvenRecipe> cokeOvenRecipes(@Nonnull Level level) { return IECokeOvenBridge.recipes(level); }

    @Override @Nullable public ICCokeOvenRecipe cokeOvenRecipeById(@Nonnull Level level, @Nonnull ResourceLocation id) { return IECokeOvenBridge.getById(level, id); }

    @Override @Nonnull public ICRecipeType<?> cokeOvenRecipeType() { return IECokeOvenBridge.recipeType(); }

    @Override public boolean isFluidPipe(@Nullable BlockEntity tile) { return IEFluidPipeBridge.isPipe(tile); }

    @Override public void refreshFluidPipe(@Nonnull BlockEntity tile, @Nonnull Direction side) { IEFluidPipeBridge.refreshConnection(tile, side); }

    @Override public void markPressurized(@Nonnull FluidStack stack) { IEFluidPipeBridge.markPressurized(stack); }

    @Override public boolean isPressurized(@Nonnull FluidStack stack) { return IEFluidPipeBridge.isPressurized(stack); }

    @Override public void stripPressure(@Nonnull FluidStack stack) { IEFluidPipeBridge.stripPressure(stack); }

    @Override @Nonnull public ItemStack preferredStack(@Nonnull ItemStack[] stacks) { return IERecipeBridge.preferredStack(stacks); }

    @Override public int heatExternal(@Nonnull BlockEntity target, int energyAvailable, boolean redstone) { return ICMods.immersiveEngineering() ? IEHeaterBridge.heatExternal(target, energyAvailable, redstone) : 0; }

    @Override @Nonnull public List<ICFurnaceRecipe> furnaceRecipes(@Nonnull Level level) { return IEFurnaceBridge.recipes(level); }

    @Override @Nonnull public ItemStack preferredOre(@Nonnull Level level, @Nonnull TagKey<Item> tag) { return IERecipeBridge.preferredTagStack(level, tag); }

    @Override @Nonnull public ItemStack cokeBlock() { return IECokeOvenBridge.cokeBlock(); }

    @Override @Nullable public InteractionResult toggleSide(@Nonnull Level level, @Nonnull BlockPos pos, @Nonnull Direction side, @Nonnull Player player) { return IESideToggle.toggle(level, pos, side, player); }
}
