package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.SpecialManualElements;
import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class IEImagePage extends SpecialManualElements {
    private static final int TEXT_WIDTH = 120;
    private static final int GAP = 5;
    private final ResourceLocation texture;
    private final int drawW;
    private final int drawH;

    public IEImagePage(ManualInstance manual, ResourceLocation texture, int drawW, int drawH) {
        super(manual);
        this.texture = texture;
        this.drawW = drawW;
        this.drawH = drawH;
    }

    @Override public void render(GuiGraphics graphics, ManualScreen gui, int x, int y, int mx, int my) {
        int xOff = TEXT_WIDTH / 2 - drawW / 2;
        graphics.fillGradient(x + xOff - 2, y - 2, x + xOff + drawW + 2, y + drawH + 2, 0xffeaa74c, 0xfff6b059);
        graphics.fillGradient(x + xOff - 1, y - 1, x + xOff + drawW + 1, y + drawH + 1, 0xffc68e46, 0xffbe8844);
        ManualUtils.drawTexturedRect(graphics, texture, x + xOff, y, drawW, drawH, 0, 1, 0, 1);
    }

    @Override public boolean listForSearch(String searchTag) { return false; }

    @Override public int getPixelsTaken() { return drawH + GAP; }
}
