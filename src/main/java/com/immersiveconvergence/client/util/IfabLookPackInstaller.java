package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.util.ICPacks;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.server.packs.PackType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

public final class IfabLookPackInstaller {
    private static final String PACK_ID = "ic_ifab_look";

    private IfabLookPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(ICMods.IMMERSIVE_FABRICATION)) { return; }
        ICPacks.addBuiltIn(event, ICLib.MODID, "ic_ifab_pack", PACK_ID, "Immersive Convergence Immersive Fabrication look", PackType.CLIENT_RESOURCES);
    }
}
