package com.immersiveconvergence.api.crafting.builders;

import com.immersiveconvergence.api.crafting.conditions.ICIEEnabledCondition;

import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;

public final class ICIEConditional {
    private ICIEConditional() {}

    public static Consumer<FinishedRecipe> wrap(Consumer<FinishedRecipe> out, ICondition... extra) { return recipe -> out.accept(new Wrapped(recipe, extra)); }

    static void addConditions(JsonObject json, ICondition... extra) {
        ICondition[] all = new ICondition[extra.length + 1];
        all[0] = ICIEEnabledCondition.INSTANCE;
        System.arraycopy(extra, 0, all, 1, extra.length);
        json.add("conditions", CraftingHelper.serialize(all));
    }

    private record Wrapped(FinishedRecipe recipe, ICondition[] extra) implements FinishedRecipe {
        @Override public void serializeRecipeData(@Nonnull JsonObject json) { recipe.serializeRecipeData(json); }

        @Override public @Nonnull JsonObject serializeRecipe() {
            JsonObject json = recipe.serializeRecipe();
            addConditions(json, extra);
            return json;
        }

        @Override public @Nonnull ResourceLocation getId() { return recipe.getId(); }

        @Override public @Nonnull RecipeSerializer<?> getType() { return recipe.getType(); }

        @Override public @Nullable JsonObject serializeAdvancement() {
            JsonObject json = recipe.serializeAdvancement();
            if (json != null) { addConditions(json, extra); }
            return json;
        }

        @Override public @Nullable ResourceLocation getAdvancementId() { return recipe.getAdvancementId(); }
    }
}
