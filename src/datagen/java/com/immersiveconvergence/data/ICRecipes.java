package com.immersiveconvergence.data;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.crafting.conditions.ICIEEnabledCondition;
import com.immersiveconvergence.common.recipes.ManualRecipe;
import com.immersiveconvergence.core.registration.ICBlocks;
import com.immersiveconvergence.core.registration.ICItems;
import com.immersiveconvergence.core.util.ICLib;

import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ItemExistsCondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;

public class ICRecipes extends RecipeProvider {
    public ICRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) { super(output, registries); }

    @Override protected void buildRecipes(@Nonnull RecipeOutput output) {
        barrel(output, ICBlocks.BARREL_OPEN, "barrel_open", "S S", "iron");
        barrel(output, ICBlocks.BARREL_STEEL, "barrel_steel", "SSS", "steel");
        barrel(output, ICBlocks.BARREL_METAL, "barrel_metal", "SSS", "iron");
        manual(output);
        formationTool(output, "formation_tool", "electrum", new ModLoadedCondition(ICMods.IMMERSIVE_ENGINEERING));
        formationTool(output, "formation_tool_ifab", "aluminum", new ModLoadedCondition(ICMods.IMMERSIVE_FABRICATION), new NotCondition(new ModLoadedCondition(ICMods.IMMERSIVE_ENGINEERING)));
    }

    private void formationTool(RecipeOutput output, String name, String metal, ICondition... conditions) {
        if (ICItems.FORMATION_TOOL == null) { return; }
        ICondition[] all = new ICondition[conditions.length + 1];
        all[0] = new ItemExistsCondition(ICLib.MODID, "formation_tool");
        System.arraycopy(conditions, 0, all, 1, conditions.length);
        TagKey<Item> iron = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/iron"));
        TagKey<Item> ingot = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/" + metal));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ICItems.FORMATION_TOOL.get(), 1).define('I', iron).define('E', ingot).pattern(" I ").pattern(" EI").pattern("I  ").unlockedBy("has_iron_ingot", has(iron)).save(output.withConditions(all), ICLib.rl(name));
    }

    private void manual(RecipeOutput output) {
        if (ICItems.MANUAL == null) { return; }
        TagKey<Item> toggle = ItemTags.create(ICLib.rl("tools/toggle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ICItems.MANUAL.get(), 1).requires(Items.BOOK).requires(toggle).unlockedBy("has_book", has(Items.BOOK)).save(new ManualOutput(output.withConditions(new ItemExistsCondition(ICLib.MODID, "manual"))), ICLib.rl("manual"));
    }

    private record ManualOutput(RecipeOutput delegate) implements RecipeOutput {
        @Override public void accept(@Nonnull ResourceLocation id, @Nonnull Recipe<?> recipe, @Nullable AdvancementHolder advancement, @Nonnull ICondition... conditions) { delegate.accept(id, new ManualRecipe((ShapelessRecipe) recipe), advancement, conditions); }

        @Override @Nonnull public Advancement.Builder advancement() { return delegate.advancement(); }
    }

    private void barrel(RecipeOutput output, @Nullable ICBlocks.ICBlockEntry<?> entry, String name, String top, String metal) {
        if (entry == null) { return; }
        TagKey<Item> slab = ItemTags.create(ICLib.rl("slab/sheetmetal_" + metal));
        TagKey<Item> sheet = ItemTags.create(ICLib.rl("sheetmetal/" + metal));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, entry.get().asItem(), 1).define('S', slab).define('B', sheet).pattern(top).pattern("B B").pattern("BBB").unlockedBy("has_slab_sheetmetal_" + metal, has(slab)).save(output.withConditions(ICIEEnabledCondition.INSTANCE, new ItemExistsCondition(ICLib.MODID, name)), ICLib.rl(name));
    }
}
