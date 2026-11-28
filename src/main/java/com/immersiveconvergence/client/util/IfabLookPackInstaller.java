package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.core.lib.ICLib;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.PathPackResources;

public final class IfabLookPackInstaller {
    private static final String PACK_ID = "ic_ifab_look";

    private IfabLookPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !ModList.get().isLoaded(ICMods.IMMERSIVE_FABRICATION)) { return; }
        var modFile = ModList.get().getModFileById(ICLib.MODID).getFile();
        event.addRepositorySource(consumer -> {
            Pack pack = Pack.readMetaAndCreate(PACK_ID, Component.literal("Immersive Convergence Immersive Fabrication look"), true, id -> new PathPackResources(id, true, modFile.findResource("ic_ifab_pack")), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) { consumer.accept(pack); }
        });
    }
}
