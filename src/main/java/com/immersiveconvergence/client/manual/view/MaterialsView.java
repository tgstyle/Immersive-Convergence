package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.manual.ICManualMultiblocks;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;

import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MaterialsView implements SpreadView {
    private final String multiblockId;
    private final RowList list;
    private int spread;

    public MaterialsView(ManualContext ctx, String multiblockId, int spread) {
        this.multiblockId = multiblockId;
        List<RowList.Row> rows = new ArrayList<>();
        ICManualMultiblock multiblock = ICManualMultiblocks.get(multiblockId.toLowerCase(Locale.ROOT));
        if (multiblock != null) {
            for (ICManualMaterial material : multiblock.materials()) { rows.add(new RowList.Row(material)); }
        }
        this.list = new RowList(ctx, rows, 9);
        setSpread(spread);
    }

    @Override
    public SpreadRef ref() { return SpreadRef.materials(multiblockId, spread); }

    @Override
    public int spreadCount() { return list.spreadCount(); }

    @Override
    public int spread() { return spread; }

    @Override
    public void setSpread(int spread) { this.spread = Math.clamp(spread, 0, Math.max(0, spreadCount() - 1)); }

    @Override
    public boolean showsPageArrows() { return spreadCount() > 1; }

    @Override
    public void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) { list.draw(canvas, sx, sy, spread, mouseX, mouseY); }

    @Override
    public boolean mouseClicked(int sx, int sy, double mouseX, double mouseY, int button) { return false; }

    @Override
    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) { return list.tooltip(sx, sy, spread, mouseX, mouseY); }

    @Override
    public String title() { return I18n.get("manual.widget.mb.materials.title"); }
}
