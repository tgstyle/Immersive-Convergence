package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.client.manual.view.ManualContext;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Mouse;

public final class BottomBar {
    public static final int BACK = 0, FORWARD = 1, HOME = 2, INDEX = 3, HISTORY = 4, FIELD = 5, NONE = -1;
    private static final int RIBBON_X = 46, RIBBON_Y = 180, BUTTON_SIZE = 10, BUTTON_X = 2, BUTTON_Y = 2, BUTTON_STEP = 14;
    private static final int FIELD_X = 74, FIELD_Y = 1;
    private static final String[] KEYS = {"manual.ui.back", "manual.ui.forward", "manual.ui.home", "manual.ui.index", "manual.ui.history", "manual.ui.search"};
    private final ManualContext ctx;
    private final SearchField field;

    public BottomBar(ManualContext ctx, SearchField field) {
        this.ctx = ctx;
        this.field = field;
    }

    public void draw(ManualCanvas c, int sx, int sy, boolean canBack, boolean canForward, int mouseX, int mouseY) {
        SheetPainter p = ctx.painter();
        int rx = sx + RIBBON_X;
        int ry = sy + RIBBON_Y;
        p.blit(field.focused() ? ManualTextures.BOTTOM_RIBBON_FOCUSED : ManualTextures.BOTTOM_RIBBON, rx, ry);
        int hit = buttonAt(rx, ry, mouseX, mouseY);
        for (int i = 0; i < 5; i++) {
            int bx = rx + BUTTON_X + BUTTON_STEP * i;
            int by = ry + BUTTON_Y;
            boolean enabled = enabled(i, canBack, canForward);
            int state = 0;
            if (enabled && hit == i) {
                state = Mouse.isButtonDown(0) ? 2 : 1;
            }
            p.blit(ManualTextures.RIBBON_BUTTONS.state(i, 5).state(state, 3), bx, by);
            if (!enabled) {
                c.fill(bx, by, BUTTON_SIZE, BUTTON_SIZE, ManualColors.DISABLED_OVERLAY);
            }
        }
        field.draw(c, p, rx + FIELD_X, ry + FIELD_Y, mouseX, mouseY);
    }

    public int click(int sx, int sy, int mouseX, int mouseY, int button, boolean canBack, boolean canForward) {
        int rx = sx + RIBBON_X;
        int ry = sy + RIBBON_Y;
        if (field.mouseClicked(rx + FIELD_X, ry + FIELD_Y, mouseX, mouseY, button)) {
            return FIELD;
        }
        int hit = buttonAt(rx, ry, mouseX, mouseY);
        if (button == 0 && hit != NONE && enabled(hit, canBack, canForward)) {
            return hit;
        }
        return NONE;
    }

    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) {
        int rx = sx + RIBBON_X;
        int ry = sy + RIBBON_Y;
        int hit = buttonAt(rx, ry, mouseX, mouseY);
        if (hit == NONE && inField(rx + FIELD_X, ry + FIELD_Y, mouseX, mouseY)) {
            hit = FIELD;
        }
        if (hit == NONE) {
            return Collections.emptyList();
        }
        return Collections.singletonList(I18n.format(KEYS[hit]));
    }

    private static boolean enabled(int index, boolean canBack, boolean canForward) {
        if (index == BACK) {
            return canBack;
        }
        return index != FORWARD || canForward;
    }

    private static boolean inField(int fx, int fy, int mouseX, int mouseY) {
        return mouseX >= fx && mouseX < fx + SearchField.WIDTH && mouseY >= fy && mouseY < fy + SearchField.HEIGHT;
    }

    private static int buttonAt(int rx, int ry, int mouseX, int mouseY) {
        int dy = mouseY - (ry + BUTTON_Y);
        int dx = mouseX - (rx + BUTTON_X);
        if (dy < 0 || dy >= BUTTON_SIZE || dx < 0) {
            return NONE;
        }
        int i = dx / BUTTON_STEP;
        if (i > HISTORY || dx % BUTTON_STEP >= BUTTON_SIZE) {
            return NONE;
        }
        return i;
    }
}
