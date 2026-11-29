package com.immersiveconvergence.core.manual.registry;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DataResult;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nullable;

public final class ManualRecipes {
    private static final char SEPARATOR = '@';
    private static final char COMPONENTS = '#';
    private static final Map<String, Optional<CraftingRecipe>> FOUND = new HashMap<>();
    private static final Map<String, ItemStack> ICONS = new HashMap<>();

    private ManualRecipes() {}

    public static String reference(ItemStack stack, Supplier<HolderLookup.Provider> registries) {
        StringBuilder out = new StringBuilder().append(BuiltInRegistries.ITEM.getKey(stack.getItem())).append(SEPARATOR);
        DataComponentPatch patch = stack.getComponentsPatch();
        if (!patch.isEmpty()) {
            DataResult<Tag> encoded = DataComponentPatch.CODEC.encodeStart(registries.get().createSerializationContext(NbtOps.INSTANCE), patch);
            encoded.result().ifPresent(tag -> out.append(COMPONENTS).append(Base64.getUrlEncoder().withoutPadding().encodeToString(tag.toString().getBytes(StandardCharsets.UTF_8))));
        }
        return out.toString();
    }

    @Nullable
    public static CraftingRecipe find(String argument, RecipeManager manager, RegistryAccess registries) {
        if (argument.indexOf(SEPARATOR) < 0) {
            ResourceLocation id = ResourceLocation.tryParse(argument);
            return id == null ? null : manager.byKey(id).map(RecipeHolder::value).filter(CraftingRecipe.class::isInstance).map(CraftingRecipe.class::cast).orElse(null);
        }
        return FOUND.computeIfAbsent(argument, key -> Optional.ofNullable(search(key, manager, registries))).orElse(null);
    }

    public static void clear() {
        FOUND.clear();
        ICONS.clear();
    }

    public static ItemStack icon(@Nullable String reference, Supplier<HolderLookup.Provider> registries) {
        if (reference == null || reference.isEmpty()) { return ItemStack.EMPTY; }
        return ICONS.computeIfAbsent(reference, key -> readIcon(key, registries));
    }

    private static ItemStack readIcon(String reference, Supplier<HolderLookup.Provider> registries) {
        if (reference.indexOf(SEPARATOR) >= 0) { return stack(reference, registries.get()); }
        ResourceLocation id = ResourceLocation.tryParse(reference);
        Optional<Item> item = id == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(id);
        return item.map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    public static String label(String argument, HolderLookup.Provider registries) {
        if (argument.indexOf(SEPARATOR) < 0) { return argument; }
        ItemStack stack = stack(argument, registries);
        return stack.isEmpty() ? argument.substring(0, argument.indexOf(SEPARATOR)) : stack.getHoverName().getString();
    }

    @Nullable
    private static CraftingRecipe search(String argument, RecipeManager manager, RegistryAccess registries) {
        ItemStack wanted = stack(argument, registries);
        if (wanted.isEmpty()) { return null; }
        RecipeHolder<CraftingRecipe> best = null;
        int bestFilled = -1;
        for (RecipeHolder<CraftingRecipe> holder : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack output = holder.value().getResultItem(registries);
            if (output.isEmpty() || !ItemStack.isSameItemSameComponents(output, wanted)) { continue; }
            int filled = filled(holder.value());
            if (best == null || filled > bestFilled || filled == bestFilled && holder.id().toString().compareTo(best.id().toString()) < 0) {
                best = holder;
                bestFilled = filled;
            }
        }
        return best == null ? null : best.value();
    }

    private static int filled(CraftingRecipe recipe) {
        int filled = 0;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.getItems().length > 0) { filled++; }
        }
        return filled;
    }

    private static ItemStack stack(String argument, HolderLookup.Provider registries) {
        int separator = argument.indexOf(SEPARATOR);
        int components = argument.indexOf(COMPONENTS, separator);
        ResourceLocation id = ResourceLocation.tryParse(argument.substring(0, separator));
        Optional<Item> item = id == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(id);
        if (item.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack stack = new ItemStack(item.get());
        if (components < 0) { return stack; }
        try {
            Tag tag = TagParser.parseTag(new String(Base64.getUrlDecoder().decode(argument.substring(components + 1)), StandardCharsets.UTF_8));
            Optional<DataComponentPatch> patch = DataComponentPatch.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result();
            patch.ifPresent(stack::applyComponents);
            return stack;
        }
        catch (CommandSyntaxException | IllegalArgumentException e) { return ItemStack.EMPTY; }
    }
}
