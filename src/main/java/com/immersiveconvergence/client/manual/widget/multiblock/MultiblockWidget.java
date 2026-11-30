package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.manual.ICManualMultiblocks;
import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.multiblock.client.ClientMultiblocks;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.client.manual.widget.OpensSpread;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.layout.WidgetSizer;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MultiblockWidget implements ICManualWidget, OpensSpread {
    private static final int PANEL = 116, BORDER = 8, VIEW = PANEL - 2 * BORDER;
    private static final int STRIP_Y = 116, LIST_W = 116, ROW_H = 9, WIDE_LIST_X = 132;
    private static final int WIDE_ROWS = PageGeometry.NAV_TOP_PX / ROW_H;

    private final String id;
    private final boolean wide;
    private boolean ready;
    private ICManualMultiblock multiblock;
    private ViewState state;
    private StructureAccess access;
    private MultiblockRender render;
    private MultiblockPicker picker;
    private MaterialList list;
    private ControlStrip strip;
    private List<ICManualMaterial> materials = Collections.emptyList();

    private MultiblockWidget(String id, boolean wide) {
        this.id = id;
        this.wide = wide;
    }

    @Override public int height(ICLayout layout) { return wide ? WidgetSizer.SPREAD : WidgetSizer.FULL_PAGE; }

    @Override public void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial) {
        init();
        ManualCanvas manual = canvas instanceof ManualCanvas c ? c : null;
        SheetPainter painter = manual == null ? null : new SheetPainter(manual);
        if (painter != null) { painter.nineSlice(ManualTextures.VIEW_PANEL, x, y, PANEL, PANEL); }
        if (multiblock == null) {
            canvas.drawString(I18n.get("manual.widget.mb.unknown", id), x + BORDER, y + BORDER, ManualColors.DEAD);
            return;
        }
        ICManualMaterial highlighted = state.highlight() >= 0 && state.highlight() < materials.size() ? materials.get(state.highlight()) : null;
        if (manual != null) { render.draw(manual, access, state, multiblock, x + BORDER, y + BORDER, VIEW, VIEW, highlighted); }
        strip.draw(canvas, x, y + STRIP_Y, mouseX, mouseY);
        if (wide && painter != null) { list.draw(canvas, painter, x + WIDE_LIST_X, y, LIST_W, WIDE_ROWS, mouseX, mouseY); }
    }

    @Override public boolean mouseClicked(int x, int y, int mouseX, int mouseY, int button) {
        if (multiblock == null || button != 0) { return false; }
        if (strip.click(x, y + STRIP_Y, mouseX, mouseY)) { return true; }
        return wide && list.click(x + WIDE_LIST_X, y, mouseX, mouseY, WIDE_ROWS);
    }

    @Override public void mouseDragged(int x, int y, int mouseX, int mouseY, int button, int dx, int dy) {
        if (multiblock == null || button != 0 || !inView(x, y, mouseX, mouseY)) { return; }
        state.orbit(dx, dy);
    }

    @Override public boolean mouseScrolled(int x, int y, int mouseX, int mouseY, int delta) {
        if (multiblock == null || delta == 0) { return false; }
        if (inView(x, y, mouseX, mouseY)) {
            state.zoom(Integer.signum(delta));
            return true;
        }
        return wide && inList(x, y, mouseX, mouseY) && list.scroll(-Integer.signum(delta), WIDE_ROWS);
    }

    @Override public SpreadRef spreadAt(int x, int y, int mouseX, int mouseY) {
        init();
        return multiblock != null && strip.onMaterials(x, y + STRIP_Y, mouseX, mouseY) ? SpreadRef.materials(id, 0) : null;
    }

    @Override public String searchText() {
        init();
        List<String> names = new ArrayList<>();
        for (ICManualMaterial material : materials) { names.add(material.stack().getHoverName().getString()); }
        return String.join(" ", names);
    }

    @Override public List<String> tooltip(int x, int y, int mouseX, int mouseY) {
        if (multiblock == null) { return Collections.emptyList(); }
        if (inView(x, y, mouseX, mouseY)) {
            ItemStack picked = picker.pick(access, state, multiblock, render.lastModel(), mouseX, mouseY);
            return picked.isEmpty() ? Collections.emptyList() : Collections.singletonList(picked.getHoverName().getString());
        }
        List<String> lines = strip.tooltip(x, y + STRIP_Y, mouseX, mouseY);
        if (!lines.isEmpty() || !wide) { return lines; }
        ItemStack hovered = list.hover(x + WIDE_LIST_X, y, mouseX, mouseY, WIDE_ROWS);
        return hovered.isEmpty() ? Collections.emptyList() : Collections.singletonList(hovered.getHoverName().getString());
    }

    private void init() {
        if (ready) { return; }
        ready = true;
        multiblock = ICManualMultiblocks.get(id.toLowerCase(Locale.ROOT));
        if (multiblock == null) { return; }
        materials = multiblock.materials();
        state = new ViewState(multiblock.sizeY());
        access = new StructureAccess(multiblock);
        render = new MultiblockRender();
        picker = new MultiblockPicker();
        list = new MaterialList(materials, state);
        boolean canFormed = multiblock instanceof ICMultiblockAdapter.Adapted adapted && ClientMultiblocks.get(adapted.wrapped()).canRenderFormedStructure();
        strip = new ControlStrip(state, multiblock.sizeY(), canFormed);
    }

    private boolean inView(int x, int y, int mouseX, int mouseY) { return mouseX >= x + BORDER && mouseX < x + BORDER + VIEW && mouseY >= y + BORDER && mouseY < y + BORDER + VIEW; }

    private boolean inList(int x, int y, int mouseX, int mouseY) {
        int left = x + WIDE_LIST_X;
        return mouseX >= left && mouseX < left + LIST_W && mouseY >= y && mouseY < y + WIDE_ROWS * ROW_H;
    }

    public static final class Type implements ICManualWidgetType {
        @Override public String id() { return "multiblock"; }

        @Override public ICManualWidget parse(String args) {
            WidgetSyntax syntax = WidgetSyntax.parse("multiblock " + args);
            List<String> positional = syntax.positional();
            return new MultiblockWidget(positional.isEmpty() ? "" : positional.getFirst(), syntax.flag("wide"));
        }
    }
}
