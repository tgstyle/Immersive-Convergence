package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.manual.client.ICRecipeFrame;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.client.manual.gfx.ManualColors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.oredict.OreDictionary;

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
    private final boolean small;

    public CraftingRecipeRenderer(boolean small) { this.small = small; }

    @Override
    public boolean matches(String recipeId) { return false; }

    @Override
    public int size() { return small ? ICRecipeFrame.COMPACT_HEIGHT : ICRecipeFrame.CRAFTING_HEIGHT; }

    @Override
    public void render(ICCanvas canvas, ICLayout layout, String recipeId, int x, int y, int mouseX, int mouseY) {
        IRecipe recipe = CraftingManager.REGISTRY.getObject(new ResourceLocation(recipeId));
        if (recipe == null || recipe.getRecipeOutput().isEmpty()) {
            missing(canvas, x, y, recipeId);
            return;
        }
        long second = System.currentTimeMillis() / 1000;
        List<ItemStack> inputs = inputs(recipe, second);
        int filled = 0;
        for (ItemStack input : inputs) {
            if (!input.isEmpty()) { filled++; }
        }
        if (small && filled <= 2) {
            drawCompact(canvas, recipe, inputs, x, y, mouseX, mouseY);
        } else if (small) {
            GlStateManager.pushMatrix();
            canvas.translate(x, y);
            canvas.scale(SMALL_SCALE);
            drawFull(canvas, recipe, inputs, 0, 0, Math.round((mouseX - x) / SMALL_SCALE), Math.round((mouseY - y) / SMALL_SCALE));
            GlStateManager.popMatrix();
        } else {
            drawFull(canvas, recipe, inputs, x, y, mouseX, mouseY);
        }
    }

    private static void drawCompact(ICCanvas canvas, IRecipe recipe, List<ItemStack> inputs, int x, int y, int mouseX, int mouseY) {
        ICRecipeFrame.compactBackdrop(canvas, x, y);
        int slot = 0;
        for (ItemStack input : inputs) {
            if (input.isEmpty()) { continue; }
            stack(canvas, input, x + ICRecipeFrame.COMPACT_INPUT_X + slot * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, y + ICRecipeFrame.COMPACT_INPUT_Y + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
            slot++;
        }
        stack(canvas, recipe.getRecipeOutput(), x + ICRecipeFrame.COMPACT_OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + ICRecipeFrame.COMPACT_OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    private static void drawFull(ICCanvas canvas, IRecipe recipe, List<ItemStack> inputs, int x, int y, int mouseX, int mouseY) {
        ICRecipeFrame.craftingBackdrop(canvas, x, y);
        int width = Math.min(GRID, width(recipe, inputs.size()));
        for (int i = 0; i < inputs.size(); i++) {
            ItemStack input = inputs.get(i);
            int column = i % width;
            int row = i / width;
            if (input.isEmpty() || row >= GRID) { continue; }
            stack(canvas, input, x + ICRecipeFrame.CRAFTING_GRID_X + column * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, y + ICRecipeFrame.CRAFTING_GRID_Y + row * ICRecipeFrame.SLOT_SIZE + ICRecipeFrame.SLOT_ITEM_INSET, mouseX, mouseY);
        }
        stack(canvas, recipe.getRecipeOutput(), x + ICRecipeFrame.CRAFTING_OUTPUT_X + ICRecipeFrame.OUTPUT_ITEM_INSET, y + ICRecipeFrame.CRAFTING_OUTPUT_Y + ICRecipeFrame.OUTPUT_ITEM_INSET, mouseX, mouseY);
    }

    private static int width(IRecipe recipe, int count) {
        if (recipe instanceof IShapedRecipe) { return Math.max(1, ((IShapedRecipe) recipe).getRecipeWidth()); }
        return count > 6 ? 3 : count > 1 ? 2 : 1;
    }

    private static List<ItemStack> inputs(IRecipe recipe, long second) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        List<ItemStack> inputs = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            ItemStack[] matching = ingredient.getMatchingStacks();
            inputs.add(matching.length == 0 ? ItemStack.EMPTY : variant(matching[(int) (second % matching.length)], second));
            if (inputs.size() == GRID * GRID) { break; }
        }
        return inputs;
    }

    public static ItemStack variant(ItemStack stack, long second) {
        if (stack.isEmpty() || stack.getMetadata() != OreDictionary.WILDCARD_VALUE) { return stack; }
        NonNullList<ItemStack> subItems = NonNullList.create();
        stack.getItem().getSubItems(CreativeTabs.SEARCH, subItems);
        if (subItems.isEmpty()) { return new ItemStack(stack.getItem(), stack.getCount()); }
        ItemStack picked = subItems.get((int) (second % subItems.size())).copy();
        picked.setCount(stack.getCount());
        return picked;
    }

    public static void stack(ICCanvas canvas, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        canvas.drawItem(stack, x, y);
        Minecraft mc = Minecraft.getMinecraft();
        mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRenderer, stack, x, y, null);
        GlStateManager.disableLighting();
        GlStateManager.color(1, 1, 1, 1);
        if (mouseX >= x && mouseX < x + ITEM_SIZE && mouseY >= y && mouseY < y + ITEM_SIZE) {
            canvas.tooltip(stack.getTooltip(mc.player, ITooltipFlag.TooltipFlags.NORMAL));
        }
    }

    public static void missing(ICCanvas canvas, int x, int y, String recipeId) {
        ICRecipeFrame.machineBackdrop(canvas, x, y, ICRecipeFrame.COMPACT_WIDTH, ICRecipeFrame.COMPACT_HEIGHT);
        canvas.drawString(I18n.format("manual.widget.recipe.missing", "").trim(), x + MISSING_INSET, y + MISSING_TOP, ManualColors.DIM);
        canvas.drawString(fit(canvas, recipeId), x + MISSING_INSET, y + MISSING_TOP + MISSING_LINE, ManualColors.DIM);
    }

    private static String fit(ICCanvas canvas, String text) {
        if (canvas.stringWidth(text) <= MISSING_WIDTH) { return text; }
        String cut = text;
        while (!cut.isEmpty() && canvas.stringWidth(cut + "...") > MISSING_WIDTH) { cut = cut.substring(0, cut.length() - 1); }
        return cut + "...";
    }
}
