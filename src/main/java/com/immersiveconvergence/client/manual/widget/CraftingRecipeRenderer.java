package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.manual.client.ICRecipeFrame;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.client.manual.gfx.ManualColors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public class CraftingRecipeRenderer implements ICRecipeRenderer {
    private static final int GRID = 3;
    private static final int ITEM_SIZE = 16;
    private static final float SMALL_SCALE = 0.53F;
    private static final int MISSING_INSET = 8;
    private static final int MISSING_TOP = 8;
    private static final int MISSING_WIDTH = 100;
    private static final int MISSING_LINE = 9;
    private static final int COUNT_RIGHT = 17;
    private static final int COUNT_TOP = 9;
    private final boolean small;

    public CraftingRecipeRenderer(boolean small) { this.small = small; }

    @Override
    public boolean matches(String recipeId) { return false; }

    @Override
    public int size() { return small ? ICRecipeFrame.COMPACT_HEIGHT : ICRecipeFrame.CRAFTING_HEIGHT; }

    @Override
    public void render(ICCanvas canvas, ICLayout layout, String recipeId, int x, int y, int mouseX, int mouseY) {
        ResourceLocation id = ResourceLocation.tryParse(recipeId);
        Minecraft mc = Minecraft.getInstance();
        Recipe<?> found = id == null || mc.level == null ? null : mc.level.getRecipeManager().byKey(id).map(RecipeHolder::value).orElse(null);
        if (!(found instanceof CraftingRecipe recipe) || recipe.getResultItem(mc.level.registryAccess()).isEmpty()) {
            missing(canvas, x, y, recipeId);
            return;
        }
        ItemStack output = recipe.getResultItem(mc.level.registryAccess());
        long second = System.currentTimeMillis() / 1000;
        List<ItemStack> inputs = inputs(recipe, second);
        int filled = 0;
        for (ItemStack input : inputs) {
            if (!input.isEmpty()) { filled++; }
        }
        if (small && filled <= 2) {
            drawCompact(canvas, output, inputs, x, y, mouseX, mouseY);
        } else if (small) {
            canvas.translate(x, y);
            canvas.scale(SMALL_SCALE);
            drawFull(canvas, recipe, output, inputs, 0, 0, Math.round((mouseX - x) / SMALL_SCALE), Math.round((mouseY - y) / SMALL_SCALE));
            canvas.scale(1 / SMALL_SCALE);
            canvas.translate(-x, -y);
        } else {
            drawFull(canvas, recipe, output, inputs, x, y, mouseX, mouseY);
        }
    }

    private static void drawCompact(ICCanvas canvas, ItemStack output, List<ItemStack> inputs, int x, int y, int mouseX, int mouseY) {
        ICRecipeFrame.compactBackdrop(canvas, x, y);
        int slot = 0;
        for (ItemStack input : inputs) {
            if (input.isEmpty()) { continue; }
            stack(canvas, input, x + ICRecipeFrame.COMPACT_INPUT_X + slot * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, y + ICRecipeFrame.COMPACT_INPUT_Y + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
            slot++;
        }
        stack(canvas, output, x + ICRecipeFrame.COMPACT_OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + ICRecipeFrame.COMPACT_OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    private static void drawFull(ICCanvas canvas, CraftingRecipe recipe, ItemStack output, List<ItemStack> inputs, int x, int y, int mouseX, int mouseY) {
        ICRecipeFrame.craftingBackdrop(canvas, x, y);
        int width = Math.min(GRID, width(recipe, inputs.size()));
        for (int i = 0; i < inputs.size(); i++) {
            ItemStack input = inputs.get(i);
            int column = i % width;
            int row = i / width;
            if (input.isEmpty() || row >= GRID) { continue; }
            stack(canvas, input, x + ICRecipeFrame.CRAFTING_GRID_X + column * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, y + ICRecipeFrame.CRAFTING_GRID_Y + row * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
        }
        stack(canvas, output, x + ICRecipeFrame.CRAFTING_OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + ICRecipeFrame.CRAFTING_OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    private static int width(CraftingRecipe recipe, int count) {
        if (recipe instanceof ShapedRecipe shaped) { return Math.max(1, shaped.getWidth()); }
        return count > 6 ? 3 : count > 1 ? 2 : 1;
    }

    private static List<ItemStack> inputs(CraftingRecipe recipe, long second) {
        List<ItemStack> inputs = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            inputs.add(cycle(ingredient, second));
            if (inputs.size() == GRID * GRID) { break; }
        }
        return inputs;
    }

    public static ItemStack cycle(Ingredient ingredient, long second) {
        ItemStack[] matching = ingredient.getItems();
        return matching.length == 0 ? ItemStack.EMPTY : matching[(int) (second % matching.length)];
    }

    public static void stack(ICCanvas canvas, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        canvas.drawItem(stack, x, y);
        if (stack.getCount() > 1) {
            String count = String.valueOf(stack.getCount());
            canvas.drawString(count, x + COUNT_RIGHT - canvas.stringWidth(count), y + COUNT_TOP, 0xFFFFFF);
        }
        if (mouseX >= x && mouseX < x + ITEM_SIZE && mouseY >= y && mouseY < y + ITEM_SIZE) {
            Minecraft mc = Minecraft.getInstance();
            List<String> lines = new ArrayList<>();
            for (Component line : stack.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.Default.NORMAL)) { lines.add(line.getString()); }
            canvas.tooltip(lines);
        }
    }

    public static void missing(ICCanvas canvas, int x, int y, String recipeId) {
        ICRecipeFrame.machineBackdrop(canvas, x, y, ICRecipeFrame.COMPACT_WIDTH, ICRecipeFrame.COMPACT_HEIGHT);
        canvas.drawString(I18n.get("manual.widget.recipe.missing", "").trim(), x + MISSING_INSET, y + MISSING_TOP, ManualColors.DIM);
        canvas.drawString(fit(canvas, recipeId), x + MISSING_INSET, y + MISSING_TOP + MISSING_LINE, ManualColors.DIM);
    }

    private static String fit(ICCanvas canvas, String text) {
        if (canvas.stringWidth(text) <= MISSING_WIDTH) { return text; }
        String cut = text;
        while (!cut.isEmpty() && canvas.stringWidth(cut + "...") > MISSING_WIDTH) { cut = cut.substring(0, cut.length() - 1); }
        return cut + "...";
    }
}
