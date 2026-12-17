package com.immersiveconvergence.api.util;

import com.immersiveconvergence.api.block.ICBlockBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ICOreDict {
    private ICOreDict() {}

    public static void registerEnum(ICBlockBase<?> block, String prefix) {
        for (Enum<?> type : block.enumValues) { OreDictionary.registerOre(prefix + camel(type.name().toLowerCase(Locale.ROOT)), new ItemStack(block, 1, type.ordinal())); }
    }

    public static List<ItemStack> oreStacks(String... names) {
        List<ItemStack> list = new ArrayList<>();
        for (String name : names) {
            if (!OreDictionary.doesOreNameExist(name)) { continue; }
            for (ItemStack stack : OreDictionary.getOres(name)) { list.add(single(stack)); }
        }
        return list;
    }

    public static List<ItemStack> singleStacks(List<ItemStack> stacks) {
        List<ItemStack> list = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) { list.add(single(stack)); }
        }
        return list;
    }

    private static ItemStack single(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    public static String camel(String name) {
        StringBuilder result = new StringBuilder();
        for (String part : name.split("_")) { result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)); }
        return result.toString();
    }
}
