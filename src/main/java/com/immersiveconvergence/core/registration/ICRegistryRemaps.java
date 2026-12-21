package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

public final class ICRegistryRemaps {
    private static final Map<ResourceLocation, ResourceLocation> RENAMES = new HashMap<>();
    private static final Set<ResourceLocation> IGNORED = new HashSet<>();
    private static final Set<String> NAMESPACES = new LinkedHashSet<>();

    static {
        rename("immersivetechnology", "rotor_creative", ICBlocks.ROTOR_CREATIVE.getId());
        rename("immersivetechnology", "heat_creative", ICBlocks.HEAT_CREATIVE.getId());
        if (ICItems.FORMATION_TOOL != null) { rename("immersivetechnology", "formation_tool", ICItems.FORMATION_TOOL.getId()); }
        boolean anyBarrel = ICBlocks.BARREL_CREATIVE != null || ICBlocks.BARREL_OPEN != null || ICBlocks.BARREL_STEEL != null || ICBlocks.BARREL_METAL != null;
        barrel("immersivetechnology", "barrel_creative", "barrel_creative", ICBlocks.BARREL_CREATIVE, anyBarrel);
        barrel("immersivetechnology", "barrel_open", "barrel_open", ICBlocks.BARREL_OPEN, anyBarrel);
        barrel("immersivetechnology", "barrel_steel", "barrel_steel", ICBlocks.BARREL_STEEL, anyBarrel);
        barrel("immersivefabrication", "metal_barrel", "barrel_metal", ICBlocks.BARREL_METAL, anyBarrel);
    }

    private ICRegistryRemaps() {}

    public static void rename(String namespace, String path, ResourceLocation to) {
        RENAMES.put(ResourceLocation.fromNamespaceAndPath(namespace, path), to);
        NAMESPACES.add(namespace);
    }

    private static void barrel(String namespace, String path, String icPath, @Nullable ICBlocks.ICBlockEntry<?> entry, boolean anyBarrel) {
        if (entry != null) { rename(namespace, path, entry.getId()); }
        else if (anyBarrel) {
            ignore(namespace, path);
            ignore(ICLib.MODID, icPath);
        }
    }

    private static void ignore(String namespace, String path) {
        IGNORED.add(ResourceLocation.fromNamespaceAndPath(namespace, path));
        NAMESPACES.add(namespace);
    }

    public static void handleRemapping(MissingMappingsEvent event) {
        handleRemapping(event, Registries.BLOCK, ForgeRegistries.BLOCKS);
        handleRemapping(event, Registries.ITEM, ForgeRegistries.ITEMS);
    }

    private static <T> void handleRemapping(MissingMappingsEvent event, ResourceKey<Registry<T>> key, IForgeRegistry<T> registry) {
        for (String namespace : NAMESPACES) {
            for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(key, namespace)) {
                if (IGNORED.contains(mapping.getKey())) {
                    mapping.ignore();
                    continue;
                }
                ResourceLocation renamed = RENAMES.get(mapping.getKey());
                if (renamed == null) { continue; }
                if (!registry.containsKey(renamed)) {
                    ICLib.IC_LOGGER.error("Registry rename sends {} to {}, but nothing is registered under that name", mapping.getKey(), renamed);
                    continue;
                }
                mapping.remap(registry.getValue(renamed));
                ICLib.IC_LOGGER.info("Remapped {} to {}", mapping.getKey(), renamed);
            }
        }
    }
}
