package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualNames;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public final class IEManualOpener {
    private IEManualOpener() {}

    public static void open(@Nullable String bookId, @Nullable String entryId, @Nullable String anchor) {
        ManualInstance manual = ManualHelper.getManual();
        if (manual == null) { return; }
        ManualScreen gui = manual.getGui(false);
        if (gui == null) { return; }
        String id = bookId + ":" + entryId;
        ResourceLocation location = entryId == null ? null : IEManualNames.location(id);
        ManualEntry entry = location == null ? null : manual.getEntry(location);
        if (entry != null && entry.getTreeNode() != null) {
            gui.setCurrentNode(entry.getTreeNode());
            gui.page = Math.max(0, entry.getPageForAnchor("p" + Math.max(0, IEManualNames.page(id, anchor))));
        }
        Minecraft.getInstance().setScreen(gui);
    }
}
