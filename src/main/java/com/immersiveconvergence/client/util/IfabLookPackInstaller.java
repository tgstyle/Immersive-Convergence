package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.util.ICPacks;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.server.packs.PackType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class IfabLookPackInstaller {
    private static final String PACK_PATH = "ic_ifab_pack";

    private IfabLookPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(ICMods.IMMERSIVE_FABRICATION)) { return; }
        ICPacks.addBuiltIn(event, ICLib.MODID, PACK_PATH, "Immersive Convergence Immersive Fabrication look", PackType.CLIENT_RESOURCES);
    }
}
