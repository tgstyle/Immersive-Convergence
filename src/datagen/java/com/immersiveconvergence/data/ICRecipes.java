package com.immersiveconvergence.data;

import com.immersiveconvergence.api.crafting.builders.ICIEConditional;
import com.immersiveconvergence.core.lib.ICLib;
import com.immersiveconvergence.core.registration.ICBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.crafting.conditions.ItemExistsCondition;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;

public class ICRecipes extends RecipeProvider {
    public ICRecipes(PackOutput output) { super(output); }

    @Override protected void buildRecipes(@Nonnull Consumer<FinishedRecipe> consumer) {
        barrel(consumer, ICBlocks.BARREL_OPEN, "barrel_open", "S S", "sheetmetal_iron");
        barrel(consumer, ICBlocks.BARREL_STEEL, "barrel_steel", "SSS", "sheetmetal_steel");
        barrel(consumer, ICBlocks.BARREL_METAL, "barrel_metal", "SSS", "sheetmetal_iron");
    }

    private void barrel(Consumer<FinishedRecipe> consumer, @Nullable ICBlocks.ICBlockEntry<?> entry, String name, String top, String metal) {
        if (entry == null) { return; }
        TagKey<Item> slab = ItemTags.create(ICLib.rl("slab/" + metal));
        TagKey<Item> sheet = ItemTags.create(ICLib.rl(metal.replace("sheetmetal_", "sheetmetal/")));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, entry.get().asItem(), 1).define('S', slab).define('B', sheet).pattern(top).pattern("B B").pattern("BBB").unlockedBy("has_" + metal, has(slab)).save(ICIEConditional.wrap(consumer, new ItemExistsCondition(ICLib.MODID, name)), ICLib.rl(name));
    }
}
