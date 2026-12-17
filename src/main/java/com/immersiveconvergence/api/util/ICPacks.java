package com.immersiveconvergence.api.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.PathPackResources;
import java.nio.file.Path;

public final class ICPacks {
    private ICPacks() {}

    public static void addBuiltIn(AddPackFindersEvent event, String modId, String folder, String packId, String title, PackType packType) {
        if (event.getPackType() != packType) { return; }
        Path path = ModList.get().getModFileById(modId).getFile().findResource(folder);
        event.addRepositorySource(consumer -> {
            Pack pack = Pack.readMetaAndCreate(packId, Component.literal(title), true, id -> new PathPackResources(id, true, path), packType, Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) { consumer.accept(pack); }
        });
    }
}
