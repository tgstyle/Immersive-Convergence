package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.core.lib.ICLib;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class IfabLookPackInstaller {
    private static final String PACK_PATH = "ic_ifab_pack";

    private IfabLookPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(ICMods.IMMERSIVE_FABRICATION)) { return; }
        event.addPackFinders(ICLib.rl(PACK_PATH), PackType.CLIENT_RESOURCES, Component.literal("Immersive Convergence Immersive Fabrication look"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
