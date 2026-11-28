package com.immersiveconvergence.data;

import com.immersiveconvergence.api.crafting.conditions.ICIEEnabledCondition;
import com.immersiveconvergence.core.lib.ICLib;
import com.immersiveconvergence.core.registration.ICBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.ItemExistsCondition;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class ICRecipes extends RecipeProvider {
    public ICRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) { super(output, registries); }

    @Override protected void buildRecipes(@Nonnull RecipeOutput output) {
        barrel(output, ICBlocks.BARREL_OPEN, "barrel_open", "S S", "iron");
        barrel(output, ICBlocks.BARREL_STEEL, "barrel_steel", "SSS", "steel");
        barrel(output, ICBlocks.BARREL_METAL, "barrel_metal", "SSS", "iron");
    }

    private void barrel(RecipeOutput output, @Nullable ICBlocks.ICBlockEntry<?> entry, String name, String top, String metal) {
        if (entry == null) { return; }
        TagKey<Item> slab = ItemTags.create(ICLib.rl("slab/sheetmetal_" + metal));
        TagKey<Item> sheet = ItemTags.create(ICLib.rl("sheetmetal/" + metal));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, entry.get().asItem(), 1).define('S', slab).define('B', sheet).pattern(top).pattern("B B").pattern("BBB").unlockedBy("has_slab_sheetmetal_" + metal, has(slab)).save(output.withConditions(ICIEEnabledCondition.INSTANCE, new ItemExistsCondition(ICLib.MODID, name)), ICLib.rl(name));
    }
}
