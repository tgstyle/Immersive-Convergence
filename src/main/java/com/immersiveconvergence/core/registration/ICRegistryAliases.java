package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ICRegistryAliases {
    private static final String IMMERSIVE_TECHNOLOGY = "immersivetechnology";
    private static final String[] IT_BARRELS = {"barrel_creative", "barrel_open", "barrel_steel"};

    private ICRegistryAliases() {}

    public static void register() {
        alias(IMMERSIVE_TECHNOLOGY, "rotor_creative", ICBlocks.ROTOR_CREATIVE.getId());
        alias(IMMERSIVE_TECHNOLOGY, "heat_creative", ICBlocks.HEAT_CREATIVE.getId());
        for (String path : IT_BARRELS) {
            alias(IMMERSIVE_TECHNOLOGY, path, ICLib.rl(path));
            BuiltInRegistries.BLOCK_ENTITY_TYPE.addAlias(ResourceLocation.fromNamespaceAndPath(IMMERSIVE_TECHNOLOGY, path), ICLib.rl(path));
        }
        alias(ICMods.IMMERSIVE_FABRICATION, "metal_barrel", ICLib.rl("barrel_metal"));
        if (ICItems.FORMATION_TOOL != null) { BuiltInRegistries.ITEM.addAlias(ResourceLocation.fromNamespaceAndPath(IMMERSIVE_TECHNOLOGY, "formation_tool"), ICItems.FORMATION_TOOL.getId()); }
    }

    private static void alias(String namespace, String path, ResourceLocation to) {
        ResourceLocation from = ResourceLocation.fromNamespaceAndPath(namespace, path);
        BuiltInRegistries.BLOCK.addAlias(from, to);
        BuiltInRegistries.ITEM.addAlias(from, to);
    }
}
