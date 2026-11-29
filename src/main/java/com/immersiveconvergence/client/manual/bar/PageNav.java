package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.view.ManualContext;

import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

public final class PageNav {
    private static final int LEFT_X = 14;
    private static final int RIGHT_X = 240;
    private static final int ARROW_Y = 162;
    private static final int ARROW_W = 18;
    private static final int ARROW_H = 10;
    private static final int PLATE_X = 114;
    private static final int PLATE_W = 44;
    private static final int PLATE_Y = 161;
    private static final int PLATE_TEXT_Y = 2;
    private final ManualContext ctx;

    public PageNav(ManualContext ctx) { this.ctx = ctx; }

    public void draw(ManualCanvas c, int sx, int sy, int spread, int count, boolean visible, int mouseX, int mouseY) {
        if (count > 1) {
            ctx.painter().blit(ManualTextures.PAGE_NUMBER_PLATE, sx + PLATE_X, sy + PLATE_Y);
            c.drawCentered(I18n.format("manual.ui.page", spread + 1, count), sx + PLATE_X + PLATE_W / 2, sy + PLATE_Y + PLATE_TEXT_Y, ManualColors.TEXT);
        }
        if (!visible) { return; }
        if (spread > 0) { ctx.painter().blitState(ManualTextures.PAGE_TURN_LEFT, state(sx + LEFT_X, sy + ARROW_Y, mouseX, mouseY), 3, sx + LEFT_X, sy + ARROW_Y); }
        if (spread < count - 1) { ctx.painter().blitState(ManualTextures.PAGE_TURN_RIGHT, state(sx + RIGHT_X, sy + ARROW_Y, mouseX, mouseY), 3, sx + RIGHT_X, sy + ARROW_Y); }
    }

    public int click(int sx, int sy, int spread, int count, boolean visible, int mouseX, int mouseY) {
        if (!visible) { return 0; }
        if (spread > 0 && over(sx + LEFT_X, sy + ARROW_Y, mouseX, mouseY)) { return -1; }
        if (spread < count - 1 && over(sx + RIGHT_X, sy + ARROW_Y, mouseX, mouseY)) { return 1; }
        return 0;
    }

    private int state(int x, int y, int mouseX, int mouseY) {
        if (!over(x, y, mouseX, mouseY)) { return 0; }
        return Mouse.isButtonDown(0) ? 2 : 1;
    }

    private boolean over(int x, int y, int mouseX, int mouseY) { return mouseX >= x && mouseX < x + ARROW_W && mouseY >= y && mouseY < y + ARROW_H; }
}
