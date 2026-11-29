package com.immersiveconvergence.core.manual.registry;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

public final class ManualRecipes {
    private static final char TAG = '#';
    private static final char REFERENCE = '@';
    private static final Map<String, Optional<CraftingRecipe>> FOUND = new HashMap<>();
    private static final Map<String, ItemStack> ICONS = new HashMap<>();

    private ManualRecipes() {}

    public static ItemStack icon(@Nullable String reference) {
        if (reference == null || reference.isEmpty()) { return ItemStack.EMPTY; }
        return ICONS.computeIfAbsent(reference, ManualRecipes::readIcon);
    }

    private static ItemStack readIcon(String reference) {
        if (reference.indexOf(REFERENCE) >= 0) { return stack(reference); }
        ResourceLocation id = ResourceLocation.tryParse(reference);
        Optional<Holder<Item>> holder = id == null ? Optional.empty() : ForgeRegistries.ITEMS.getHolder(id);
        return holder.isEmpty() || holder.get().value() == Items.AIR ? ItemStack.EMPTY : new ItemStack(holder.get().value());
    }

    public static String reference(ItemStack stack) {
        StringBuilder out = new StringBuilder().append(ForgeRegistries.ITEMS.getKey(stack.getItem())).append(REFERENCE);
        CompoundTag tag = stack.getTag();
        if (tag != null) { out.append(TAG).append(Base64.getUrlEncoder().withoutPadding().encodeToString(tag.toString().getBytes(StandardCharsets.UTF_8))); }
        return out.toString();
    }

    @Nullable
    public static CraftingRecipe find(String argument, RecipeManager manager, RegistryAccess access) {
        if (argument.indexOf(REFERENCE) < 0) {
            ResourceLocation id = ResourceLocation.tryParse(argument);
            Recipe<?> found = id == null ? null : manager.byKey(id).orElse(null);
            return found instanceof CraftingRecipe recipe ? recipe : null;
        }
        return FOUND.computeIfAbsent(argument, key -> Optional.ofNullable(search(key, manager, access))).orElse(null);
    }

    public static void clear() {
        FOUND.clear();
        ICONS.clear();
    }

    public static String label(String argument) {
        if (argument.indexOf(REFERENCE) < 0) { return argument; }
        ItemStack stack = stack(argument);
        return stack.isEmpty() ? argument.substring(0, argument.indexOf(REFERENCE)) : stack.getHoverName().getString();
    }

    @Nullable
    private static CraftingRecipe search(String argument, RecipeManager manager, RegistryAccess access) {
        ItemStack wanted = stack(argument);
        if (wanted.isEmpty()) { return null; }
        CraftingRecipe best = null;
        int bestFilled = -1;
        for (CraftingRecipe recipe : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack output = recipe.getResultItem(access);
            if (output.isEmpty() || !ItemStack.isSameItemSameTags(output, wanted)) { continue; }
            int filled = filled(recipe);
            if (best == null || filled > bestFilled || filled == bestFilled && recipe.getId().toString().compareTo(best.getId().toString()) < 0) {
                best = recipe;
                bestFilled = filled;
            }
        }
        return best;
    }

    private static int filled(CraftingRecipe recipe) {
        int filled = 0;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.getItems().length > 0) { filled++; }
        }
        return filled;
    }

    private static ItemStack stack(String argument) {
        int reference = argument.indexOf(REFERENCE);
        int tag = argument.indexOf(TAG, reference);
        ResourceLocation id = ResourceLocation.tryParse(argument.substring(0, reference));
        Optional<Holder<Item>> holder = id == null ? Optional.empty() : ForgeRegistries.ITEMS.getHolder(id);
        if (holder.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack stack = new ItemStack(holder.get().value());
        if (tag < 0) { return stack; }
        try {
            stack.setTag(TagParser.parseTag(new String(Base64.getUrlDecoder().decode(argument.substring(tag + 1)), StandardCharsets.UTF_8)));
            return stack;
        }
        catch (CommandSyntaxException | IllegalArgumentException e) { return ItemStack.EMPTY; }
    }
}
