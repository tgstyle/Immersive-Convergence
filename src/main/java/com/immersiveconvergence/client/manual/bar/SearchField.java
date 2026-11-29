package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class SearchField {
    public static final int WIDTH = 100, HEIGHT = 12;
    private static final int TEXT_X = 13, TEXT_Y = 2, TEXT_W = 76, CLEAR_X = 91, CLEAR_Y = 2, CLEAR_SIZE = 7;
    private final FontRenderer font;
    private final GuiTextField box;
    private int offset;
    private Listener listener = new Listener() {
        @Override
        public void changed(String text) {
        }

        @Override
        public void submit(String text) {
        }
    };

    public SearchField(FontRenderer font) {
        this.font = font;
        box = new GuiTextField(0, font, 0, 0, TEXT_W, HEIGHT);
        box.setEnableBackgroundDrawing(false);
        box.setTextColor(ManualColors.TEXT);
        box.setCanLoseFocus(false);
    }

    public void draw(ManualCanvas c, SheetPainter p, int x, int y, int mouseX, int mouseY) {
        p.blit(ManualTextures.MAGNIFIER, x + 2, y + 2);
        box.x = x + TEXT_X;
        box.y = y + TEXT_Y;
        box.updateCursorCounter();
        if (box.getText().isEmpty() && !box.isFocused()) {
            c.drawString(c.trim(I18n.format("manual.ui.search.hint"), TEXT_W), x + TEXT_X, y + TEXT_Y, ManualColors.HINT);
        } else {
            drawText(c);
        }
        if (!box.getText().isEmpty()) {
            int state = 0;
            if (overClear(x, y, mouseX, mouseY)) {
                state = Mouse.isButtonDown(0) ? 2 : 1;
            }
            p.blitState(ManualTextures.CLEAR_X, state, 3, x + CLEAR_X, y + CLEAR_Y);
        }
    }

    private void drawText(ManualCanvas c) {
        String text = box.getText();
        int cursor = Math.min(box.getCursorPosition(), text.length());
        offset = Math.max(0, Math.min(offset, cursor));
        while (offset < cursor && c.stringWidth(text.substring(offset, cursor)) > TEXT_W) { offset++; }
        String shown = font.trimStringToWidth(text.substring(offset), TEXT_W);
        int end = offset + shown.length();
        int from = Math.max(offset, Math.min(cursor, Math.min(box.getSelectionEnd(), text.length())));
        int to = Math.min(end, Math.max(cursor, Math.min(box.getSelectionEnd(), text.length())));
        if (from < to) {
            int left = box.x + c.stringWidth(text.substring(offset, from));
            c.fill(left, box.y - 1, c.stringWidth(text.substring(from, to)), c.fontHeight() + 1, 0x663F2F1A);
        }
        c.drawString(shown, box.x, box.y, ManualColors.TEXT);
        if (box.isFocused() && System.currentTimeMillis() / 500 % 2 == 0) {
            c.fill(box.x + c.stringWidth(text.substring(offset, cursor)), box.y - 1, 1, c.fontHeight() + 1, 0xFF000000 | ManualColors.TEXT);
        }
    }

    private void placeCursor(int mouseX) {
        String text = box.getText();
        String shown = font.trimStringToWidth(text.substring(Math.min(offset, text.length())), TEXT_W);
        box.setCursorPosition(Math.min(offset, text.length()) + font.trimStringToWidth(shown, mouseX - box.x).length());
    }

    public boolean mouseClicked(int x, int y, int mouseX, int mouseY, int button) {
        if (button == 0 && !box.getText().isEmpty() && overClear(x, y, mouseX, mouseY)) {
            box.setText("");
            listener.changed("");
            return true;
        }
        boolean inside = mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + HEIGHT;
        box.setFocused(inside);
        if (inside) {
            box.x = x + TEXT_X;
            box.y = y + TEXT_Y;
            if (button == 0) { placeCursor(mouseX); }
        }
        return inside;
    }

    public void keyTyped(char c, int key) {
        if (!box.isFocused()) { return; }
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            listener.submit(box.getText());
            return;
        }
        String before = box.getText();
        box.textboxKeyTyped(c, key);
        String after = box.getText();
        if (!after.equals(before)) { listener.changed(after); }
    }

    public boolean focused() {
        return box.isFocused();
    }

    public void focus(boolean f) {
        box.setFocused(f);
    }

    public String text() {
        return box.getText();
    }

    public void setText(String s) {
        box.setText(s);
    }

    public void listener(Listener l) {
        listener = l;
    }

    private static boolean overClear(int x, int y, int mouseX, int mouseY) {
        int cx = x + CLEAR_X;
        int cy = y + CLEAR_Y;
        return mouseX >= cx && mouseX < cx + CLEAR_SIZE && mouseY >= cy && mouseY < cy + CLEAR_SIZE;
    }

    public interface Listener {
        void changed(String text);

        void submit(String text);
    }
}
