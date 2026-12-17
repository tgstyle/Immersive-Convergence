package com.immersiveconvergence.api.util;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class ICPacks {
    private ICPacks() {}

    public static void addBuiltIn(AddPackFindersEvent event, String modId, String folder, String title, PackType packType) { event.addPackFinders(ResourceLocation.fromNamespaceAndPath(modId, folder), packType, Component.literal(title), PackSource.BUILT_IN, true, Pack.Position.TOP); }
}
