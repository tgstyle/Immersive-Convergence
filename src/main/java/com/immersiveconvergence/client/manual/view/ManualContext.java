package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedBook;

import net.minecraft.client.gui.FontRenderer;

public interface ManualContext {
    LoadedBook book();

    ICLayout layout();

    FontRenderer font();

    SheetPainter painter();

    void open(SpreadRef ref);

    void openLink(String fromEntryId, LinkTarget target);

    void turn(int delta);

    String search();

    boolean shiftDown();
}
