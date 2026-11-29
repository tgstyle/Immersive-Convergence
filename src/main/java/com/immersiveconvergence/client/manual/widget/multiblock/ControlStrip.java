package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.Region;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ControlStrip {
    private static final int BUTTON = 12, GAP = 2, INSET = 4, TOP = 4, BUTTONS = 8;
    private static final int FORMED = 0, LAYERS_ALL = 1, LAYER_UP = 2, LAYER_DOWN = 3, ZOOM_IN = 4, ZOOM_OUT = 5, RESET = 6;
    private static final String[] KEYS = {"formed", "layers_all", "layer_up", "layer_down", "zoom_in", "zoom_out", "reset", "materials"};

    private final ViewState state;
    private final int layers;
    private final boolean canFormed;
    private final Runnable toggleMaterials;

    public ControlStrip(ViewState state, int layers, boolean canFormed, Runnable toggleMaterials) {
        this.state = state;
        this.layers = layers;
        this.canFormed = canFormed;
        this.toggleMaterials = toggleMaterials;
    }

    public void draw(ICCanvas canvas, int x, int y, int mouseX, int mouseY) {
        blit(canvas, ManualTextures.CONTROL_STRIP, x, y);
        boolean down = Mouse.isButtonDown(0);
        for (int i = 0; i < BUTTONS; i++) {
            if (!visible(i)) {
                continue;
            }
            boolean over = hit(i, x, y, mouseX, mouseY);
            int cell = i % 4 * 3 + (active(i) || over && down ? 2 : over ? 1 : 0);
            blit(canvas, (i < 4 ? ManualTextures.CONTROL_ICONS_ROW1 : ManualTextures.CONTROL_ICONS_ROW2).state(cell, 12), x + INSET + i * (BUTTON + GAP), y + TOP);
        }
    }

    public boolean click(int x, int y, int mouseX, int mouseY) {
        for (int i = 0; i < BUTTONS; i++) {
            if (hit(i, x, y, mouseX, mouseY)) {
                press(i);
                return true;
            }
        }
        return false;
    }

    public List<String> tooltip(int x, int y, int mouseX, int mouseY) {
        for (int i = 0; i < BUTTONS; i++) {
            if (!hit(i, x, y, mouseX, mouseY)) {
                continue;
            }
            List<String> lines = new ArrayList<>();
            lines.add(I18n.format("manual.widget.mb." + KEYS[i]));
            if ((i == LAYER_UP || i == LAYER_DOWN) && state.layer() >= 0) {
                lines.add(I18n.format("manual.widget.mb.layer", state.layer() + 1, layers));
            }
            return lines;
        }
        return Collections.emptyList();
    }

    private void press(int i) {
        switch (i) {
            case FORMED:
                state.toggleFormed();
                break;
            case LAYERS_ALL:
                state.showAllLayers();
                break;
            case LAYER_UP:
                state.layerUp();
                break;
            case LAYER_DOWN:
                state.layerDown();
                break;
            case ZOOM_IN:
                state.zoom(1.0F);
                break;
            case ZOOM_OUT:
                state.zoom(-1.0F);
                break;
            case RESET:
                state.reset();
                break;
            default:
                toggleMaterials.run();
                break;
        }
    }

    private boolean visible(int i) { return i != FORMED || canFormed; }

    private boolean active(int i) { return i == FORMED && state.formed() || i == LAYERS_ALL && state.layer() == -1; }

    private boolean hit(int i, int x, int y, int mouseX, int mouseY) {
        int left = x + INSET + i * (BUTTON + GAP);
        return visible(i) && mouseX >= left && mouseX < left + BUTTON && mouseY >= y + TOP && mouseY < y + TOP + BUTTON;
    }

    private static void blit(ICCanvas canvas, Region r, int x, int y) {
        canvas.drawTexture(r.sheet, x, y, r.u, r.v, r.w, r.h, r.sheetW, r.sheetH);
    }
}
