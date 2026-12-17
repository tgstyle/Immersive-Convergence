package com.immersiveconvergence.client.integration.immersiveengineering;

import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualNames;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.gui.GuiManual;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT) public final class IEManualOpener {
    private IEManualOpener() {}

    public static void open(String bookId, String entryId, String anchor) {
        ManualInstance manual = ManualHelper.getManual();
        if (manual == null) { return; }
        GuiManual gui = manual.getGui();
        String id = bookId + ":" + entryId;
        String name = entryId == null ? null : IEManualNames.name(id);
        if (name != null && manual.getEntry(name) != null) {
            gui.setSelectedEntry(name);
            gui.page = Math.max(0, IEManualNames.page(id, anchor));
        }
        Minecraft.getMinecraft().displayGuiScreen(gui);
    }
}
