package com.immersiveconvergence.core.manual.registry;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

public final class ManualRecipes {
    private static final char META = '@';
    private static final char TAG = '#';
    private static final Map<String, IRecipe> FOUND = new HashMap<>();
    private static final Map<String, ItemStack> ICONS = new HashMap<>();

    private ManualRecipes() {}

    public static String reference(ItemStack stack) {
        StringBuilder out = new StringBuilder().append(Item.REGISTRY.getNameForObject(stack.getItem())).append(META).append(stack.getMetadata());
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null) { out.append(TAG).append(Base64.getUrlEncoder().withoutPadding().encodeToString(tag.toString().getBytes(StandardCharsets.UTF_8))); }
        return out.toString();
    }

    public static ItemStack icon(@Nullable String reference) {
        if (reference == null || reference.isEmpty()) { return ItemStack.EMPTY; }
        return ICONS.computeIfAbsent(reference, ManualRecipes::readIcon);
    }

    private static ItemStack readIcon(String reference) {
        if (reference.indexOf(META) >= 0) { return stack(reference); }
        Item item = Item.REGISTRY.getObject(new ResourceLocation(reference));
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Nullable
    public static IRecipe find(String argument) {
        if (argument.indexOf(META) < 0) { return CraftingManager.REGISTRY.getObject(new ResourceLocation(argument)); }
        return FOUND.computeIfAbsent(argument, ManualRecipes::search);
    }

    @Nullable
    private static IRecipe search(String argument) {
        ItemStack wanted = stack(argument);
        IRecipe best = null;
        ResourceLocation bestId = null;
        int bestFilled = -1;
        for (ResourceLocation id : CraftingManager.REGISTRY.getKeys()) {
            IRecipe recipe = CraftingManager.REGISTRY.getObject(id);
            if (recipe == null || !produces(recipe.getRecipeOutput(), wanted)) { continue; }
            int filled = filled(recipe);
            if (best == null || filled > bestFilled || filled == bestFilled && id.toString().compareTo(String.valueOf(bestId)) < 0) {
                best = recipe;
                bestId = id;
                bestFilled = filled;
            }
        }
        return best;
    }

    public static String label(String argument) {
        if (argument.indexOf(META) < 0) { return argument; }
        ItemStack stack = stack(argument);
        return stack.isEmpty() ? argument.substring(0, argument.indexOf(META)) : stack.getDisplayName();
    }

    private static boolean produces(ItemStack output, ItemStack wanted) {
        if (output.isEmpty() || wanted.isEmpty()) { return false; }
        boolean itemMatches = wanted.getMetadata() == OreDictionary.WILDCARD_VALUE ? output.getItem() == wanted.getItem() : ItemStack.areItemsEqual(output, wanted);
        return itemMatches && ItemStack.areItemStackTagsEqual(output, wanted);
    }

    private static int filled(IRecipe recipe) {
        int filled = 0;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.getMatchingStacks().length > 0) { filled++; }
        }
        return filled;
    }

    private static ItemStack stack(String argument) {
        int meta = argument.indexOf(META);
        int tag = argument.indexOf(TAG, meta);
        Item item = Item.REGISTRY.getObject(new ResourceLocation(argument.substring(0, meta)));
        if (item == null) { return ItemStack.EMPTY; }
        try {
            ItemStack stack = new ItemStack(item, 1, Integer.parseInt(argument.substring(meta + 1, tag < 0 ? argument.length() : tag)));
            if (tag >= 0) { stack.setTagCompound(JsonToNBT.getTagFromJson(new String(Base64.getUrlDecoder().decode(argument.substring(tag + 1)), StandardCharsets.UTF_8))); }
            return stack;
        }
        catch (NBTException | IllegalArgumentException e) { return ItemStack.EMPTY; }
    }
}
