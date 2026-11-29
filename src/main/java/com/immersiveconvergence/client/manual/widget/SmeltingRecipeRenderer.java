package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.manual.client.ICRecipeFrame;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.client.manual.gfx.ManualColors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import javax.annotation.Nullable;

public class SmeltingRecipeRenderer implements ICRecipeRenderer {
    private static final int INPUT_X = 8;
    private static final int INPUT_Y = 8;
    private static final int FLAME_X = 30;
    private static final int FLAME_Y = 10;
    private static final int ARROW_X = 54;
    private static final int ARROW_Y = 5;
    private static final int EXPERIENCE_Y = 22;
    private static final int OUTPUT_X = 84;
    private static final int OUTPUT_Y = 4;
    private static final long CYCLE_MILLIS = 2000;

    @Override
    public boolean matches(String recipeId) { return false; }

    @Override
    public int size() { return ICRecipeFrame.COMPACT_HEIGHT; }

    @Override
    public void render(ICCanvas canvas, ICLayout layout, String recipeId, int x, int y, int mouseX, int mouseY) {
        ResourceLocation id = ResourceLocation.tryParse(recipeId);
        Item item = id != null && BuiltInRegistries.ITEM.containsKey(id) ? BuiltInRegistries.ITEM.get(id) : null;
        ClientLevel level = Minecraft.getInstance().level;
        SmeltingRecipe recipe = level == null ? null : find(level, item);
        if (level == null || recipe == null) {
            CraftingRecipeRenderer.missing(canvas, x, y, recipeId);
            return;
        }
        long now = System.currentTimeMillis();
        ItemStack input = recipe.getIngredients().isEmpty() ? ItemStack.EMPTY : CraftingRecipeRenderer.cycle(recipe.getIngredients().getFirst(), now / 1000);
        ItemStack output = recipe.getResultItem(level.registryAccess());
        ICRecipeFrame.machineBackdrop(canvas, x, y, ICRecipeFrame.COMPACT_WIDTH, ICRecipeFrame.COMPACT_HEIGHT);
        ICRecipeFrame.slot(canvas, x + INPUT_X, y + INPUT_Y);
        ICRecipeFrame.flame(canvas, x + FLAME_X, y + FLAME_Y, 1.0F);
        ICRecipeFrame.progressArrow(canvas, x + ARROW_X, y + ARROW_Y, (now % CYCLE_MILLIS) / (float) CYCLE_MILLIS);
        ICRecipeFrame.outputSlot(canvas, x + OUTPUT_X, y + OUTPUT_Y);
        canvas.drawString(I18n.get("manual.widget.recipe.xp", recipe.getExperience()), x + ARROW_X, y + EXPERIENCE_Y, ManualColors.DIM);
        CraftingRecipeRenderer.stack(canvas, input, x + INPUT_X + ICRecipeFrame.SLOT_ITEM_INSET, y + INPUT_Y + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
        CraftingRecipeRenderer.stack(canvas, output, x + OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    @Nullable
    private static SmeltingRecipe find(ClientLevel level, @Nullable Item item) {
        if (item == null) { return null; }
        for (RecipeHolder<SmeltingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
            SmeltingRecipe recipe = holder.value();
            if (recipe.getResultItem(level.registryAccess()).getItem() == item) { return recipe; }
        }
        return null;
    }
}
