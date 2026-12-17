package com.immersiveconvergence.api;

import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused") public final class ICIntegration {
    private ICIntegration() {}

    public static List<ICFurnaceRecipe> furnaceRecipes(Level level) { return ICMods.immersiveEngineering() ? ICBridges.integration().furnaceRecipes(level) : Collections.emptyList(); }

    public static ItemStack preferredOre(Level level, TagKey<Item> tag) { return ICMods.immersiveEngineering() ? ICBridges.integration().preferredOre(level, tag) : ItemStack.EMPTY; }

    public static ItemStack cokeBlock() { return ICMods.immersiveEngineering() ? ICBridges.integration().cokeBlock() : ItemStack.EMPTY; }

    @Nullable public static InteractionResult toggleSide(Level level, BlockPos pos, Direction side, Player player) { return ICMods.immersiveEngineering() ? ICBridges.integration().toggleSide(level, pos, side, player) : null; }
}
