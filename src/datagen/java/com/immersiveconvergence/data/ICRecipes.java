package com.immersiveconvergence.data;

import com.immersiveconvergence.api.crafting.builders.ICIEConditional;
import com.immersiveconvergence.core.registration.ICBlocks;
import com.immersiveconvergence.core.registration.ICItems;
import com.immersiveconvergence.core.registration.ICRecipeSerializers;
import com.immersiveconvergence.core.util.ICLib;

import com.google.gson.JsonObject;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.ItemExistsCondition;

import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ICRecipes extends RecipeProvider {
    public ICRecipes(PackOutput output) { super(output); }

    @Override protected void buildRecipes(@Nonnull Consumer<FinishedRecipe> consumer) {
        barrel(consumer, ICBlocks.BARREL_OPEN, "barrel_open", "S S", "sheetmetal_iron");
        barrel(consumer, ICBlocks.BARREL_STEEL, "barrel_steel", "SSS", "sheetmetal_steel");
        barrel(consumer, ICBlocks.BARREL_METAL, "barrel_metal", "SSS", "sheetmetal_iron");
        manual(consumer);
        formationTool(consumer);
    }

    private void formationTool(Consumer<FinishedRecipe> consumer) {
        if (ICItems.FORMATION_TOOL == null) { return; }
        TagKey<Item> iron = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/iron"));
        TagKey<Item> electrum = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/electrum"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ICItems.FORMATION_TOOL.get(), 1).define('I', iron).define('E', electrum).pattern(" I ").pattern(" EI").pattern("I  ").unlockedBy("has_iron_ingot", has(iron)).save(ICIEConditional.wrap(consumer, new ItemExistsCondition(ICLib.MODID, "formation_tool")), ICLib.rl("formation_tool"));
    }

    private void manual(Consumer<FinishedRecipe> consumer) {
        if (ICItems.MANUAL == null) { return; }
        TagKey<Item> toggle = ItemTags.create(ICLib.rl("tools/toggle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ICItems.MANUAL.get(), 1).requires(Items.BOOK).requires(toggle).unlockedBy("has_book", has(Items.BOOK)).save(recipe -> consumer.accept(new ManualFinished(recipe)), ICLib.rl("manual"));
    }

    private record ManualFinished(FinishedRecipe recipe) implements FinishedRecipe {
        @Override public void serializeRecipeData(@Nonnull JsonObject json) {
            recipe.serializeRecipeData(json);
            addCondition(json);
        }

        @Override @Nonnull public ResourceLocation getId() { return recipe.getId(); }

        @Override @Nonnull public RecipeSerializer<?> getType() { return ICRecipeSerializers.MANUAL_BOOK.get(); }

        @Override @Nullable public JsonObject serializeAdvancement() {
            JsonObject json = recipe.serializeAdvancement();
            if (json != null) { addCondition(json); }
            return json;
        }

        @Override @Nullable public ResourceLocation getAdvancementId() { return recipe.getAdvancementId(); }

        private static void addCondition(JsonObject json) { json.add("conditions", CraftingHelper.serialize(new ICondition[]{new ItemExistsCondition(ICLib.MODID, "manual")})); }
    }

    private void barrel(Consumer<FinishedRecipe> consumer, @Nullable ICBlocks.ICBlockEntry<?> entry, String name, String top, String metal) {
        if (entry == null) { return; }
        TagKey<Item> slab = ItemTags.create(ICLib.rl("slab/" + metal));
        TagKey<Item> sheet = ItemTags.create(ICLib.rl(metal.replace("sheetmetal_", "sheetmetal/")));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, entry.get().asItem(), 1).define('S', slab).define('B', sheet).pattern(top).pattern("B B").pattern("BBB").unlockedBy("has_" + metal, has(slab)).save(ICIEConditional.wrap(consumer, new ItemExistsCondition(ICLib.MODID, name)), ICLib.rl(name));
    }
}
