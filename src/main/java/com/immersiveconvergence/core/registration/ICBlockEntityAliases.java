package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;

public final class ICBlockEntityAliases {
    private static final String[] IT_BARRELS = {"barrel_creative", "barrel_open", "barrel_steel"};

    private ICBlockEntityAliases() {}

    public static void register(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES)) { return; }
        for (String path : IT_BARRELS) { RegistryManager.ACTIVE.getRegistry(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES).addAlias(ResourceLocation.fromNamespaceAndPath("immersivetechnology", path), ResourceLocation.fromNamespaceAndPath(ICLib.MODID, path)); }
    }
}
