package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.manual.client.ICRecipeFrame;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.client.manual.gfx.ManualColors;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;

import java.util.Map;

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
        Item item = Item.REGISTRY.getObject(new ResourceLocation(recipeId));
        Map.Entry<ItemStack, ItemStack> entry = find(item);
        if (entry == null) {
            CraftingRecipeRenderer.missing(canvas, x, y, recipeId);
            return;
        }
        long now = System.currentTimeMillis();
        ItemStack input = CraftingRecipeRenderer.variant(entry.getKey(), now / 1000);
        ItemStack output = entry.getValue();
        ICRecipeFrame.machineBackdrop(canvas, x, y, ICRecipeFrame.COMPACT_WIDTH, ICRecipeFrame.COMPACT_HEIGHT);
        ICRecipeFrame.slot(canvas, x + INPUT_X, y + INPUT_Y);
        ICRecipeFrame.flame(canvas, x + FLAME_X, y + FLAME_Y, 1.0F);
        ICRecipeFrame.progressArrow(canvas, x + ARROW_X, y + ARROW_Y, (now % CYCLE_MILLIS) / (float) CYCLE_MILLIS);
        ICRecipeFrame.outputSlot(canvas, x + OUTPUT_X, y + OUTPUT_Y);
        canvas.drawString(I18n.format("manual.widget.recipe.xp", FurnaceRecipes.instance().getSmeltingExperience(output)), x + ARROW_X, y + EXPERIENCE_Y, ManualColors.DIM);
        CraftingRecipeRenderer.stack(canvas, input, x + INPUT_X + ICRecipeFrame.SLOT_ITEM_INSET, y + INPUT_Y + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
        CraftingRecipeRenderer.stack(canvas, output, x + OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    private static Map.Entry<ItemStack, ItemStack> find(Item item) {
        if (item == null) { return null; }
        for (Map.Entry<ItemStack, ItemStack> entry : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
            if (entry.getValue().getItem() == item) { return entry; }
        }
        return null;
    }
}
