package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualPages;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.gui.GuiManual;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

@SideOnly(Side.CLIENT)
public class IEImagePage extends ManualPages {
    private static final int TEXT_WIDTH = 120;
    private static final int GAP = 5;
    private final String texture;
    private final int drawW;
    private final int drawH;

    public IEImagePage(ManualInstance manual, String text, ResourceLocation texture, int drawW, int drawH) {
        super(manual, text);
        this.texture = texture.toString();
        this.drawW = drawW;
        this.drawH = drawH;
    }

    @Override
    public void initPage(GuiManual gui, int x, int y, List<GuiButton> pageButtons) {
        super.initPage(gui, x, y + drawH + GAP, pageButtons);
    }

    @Override
    public void renderPage(GuiManual gui, int x, int y, int mx, int my) {
        int xOff = TEXT_WIDTH / 2 - drawW / 2;
        gui.drawGradientRect(x + xOff - 2, y - 2, x + xOff + drawW + 2, y + drawH + 2, 0xffeaa74c, 0xfff6b059);
        gui.drawGradientRect(x + xOff - 1, y - 1, x + xOff + drawW + 1, y + drawH + 1, 0xffc68e46, 0xffbe8844);
        ManualUtils.bindTexture(texture);
        ManualUtils.drawTexturedRect(x + xOff, y, drawW, drawH, 0, 1, 0, 1);
        if (localizedText != null && !localizedText.isEmpty()) {
            ManualUtils.drawSplitString(manual.fontRenderer, localizedText, x, y + drawH + GAP, TEXT_WIDTH, manual.getTextColour());
        }
        GlStateManager.enableBlend();
    }

    @Override
    public boolean listForSearch(String search) {
        return false;
    }
}
