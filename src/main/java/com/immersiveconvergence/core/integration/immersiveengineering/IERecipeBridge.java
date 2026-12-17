package com.immersiveconvergence.core.integration.immersiveengineering;

import blusunrize.immersiveengineering.api.IEApi;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class IERecipeBridge {
    private IERecipeBridge() {}

    public static ItemStack preferredTagStack(Level level, TagKey<Item> tag) { return IEApi.getPreferredTagStack(level.registryAccess(), tag); }

    public static ItemStack preferredStack(ItemStack[] stacks) { return IEApi.getPreferredStackbyMod(stacks); }
}
