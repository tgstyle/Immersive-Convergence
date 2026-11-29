package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

public final class SearchField {
    public static final int WIDTH = 100, HEIGHT = 12;
    private static final int TEXT_X = 13, TEXT_Y = 2, TEXT_W = 76, CLEAR_X = 91, CLEAR_Y = 2, CLEAR_SIZE = 7, MAX_LENGTH = 32;
    private final Font font;
    private String text = "";
    private int cursor;
    private int anchor;
    private int offset;
    private int boxX;
    private int boxY;
    private boolean focused;
    private Listener listener = new Listener() {
        @Override
        public void changed(String text) {
        }

        @Override
        public void submit(String text) {
        }
    };

    public SearchField(Font font) { this.font = font; }

    public void draw(ManualCanvas c, SheetPainter p, int x, int y, int mouseX, int mouseY) {
        p.blit(ManualTextures.MAGNIFIER, x + 2, y + 2);
        boxX = x + TEXT_X;
        boxY = y + TEXT_Y;
        if (text.isEmpty() && !focused) { c.drawString(c.trim(I18n.get("manual.ui.search.hint"), TEXT_W), boxX, boxY, ManualColors.HINT); }
        else { drawText(c); }
        if (!text.isEmpty()) {
            int state = 0;
            if (overClear(x, y, mouseX, mouseY)) { state = BarInput.leftDown() ? 2 : 1; }
            p.blitState(ManualTextures.CLEAR_X, state, 3, x + CLEAR_X, y + CLEAR_Y);
        }
    }

    private void drawText(ManualCanvas c) {
        offset = Math.max(0, Math.min(offset, cursor));
        while (offset < cursor && c.stringWidth(text.substring(offset, cursor)) > TEXT_W) { offset++; }
        String shown = font.plainSubstrByWidth(text.substring(offset), TEXT_W);
        int end = offset + shown.length();
        int from = Math.max(offset, Math.min(cursor, anchor));
        int to = Math.min(end, Math.max(cursor, anchor));
        if (from < to) { c.fill(boxX + c.stringWidth(text.substring(offset, from)), boxY - 1, c.stringWidth(text.substring(from, to)), c.fontHeight() + 1, 0x663F2F1A); }
        c.drawString(shown, boxX, boxY, ManualColors.TEXT);
        if (focused && System.currentTimeMillis() / 500 % 2 == 0) { c.fill(boxX + c.stringWidth(text.substring(offset, cursor)), boxY - 1, 1, c.fontHeight() + 1, 0xFF000000 | ManualColors.TEXT); }
    }

    private void placeCursor(double mouseX) {
        int from = Math.min(offset, text.length());
        String shown = font.plainSubstrByWidth(text.substring(from), TEXT_W);
        cursor = from + font.plainSubstrByWidth(shown, (int) (mouseX - boxX)).length();
        anchor = cursor;
    }

    public boolean mouseClicked(int x, int y, double mouseX, double mouseY, int button) {
        if (button == 0 && !text.isEmpty() && overClear(x, y, mouseX, mouseY)) {
            setText("");
            listener.changed("");
            return true;
        }
        boolean inside = BarInput.inside(mouseX, mouseY, x, y, WIDTH, HEIGHT);
        focused = inside;
        if (inside) {
            boxX = x + TEXT_X;
            boxY = y + TEXT_Y;
            if (button == 0) { placeCursor(mouseX); }
        }
        return inside;
    }

    public boolean charTyped(char c) {
        if (!focused || !SharedConstants.isAllowedChatCharacter(c)) { return false; }
        edit(String.valueOf(c));
        return true;
    }

    public void keyPressed(int key) {
        if (!focused) { return; }
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            listener.submit(text);
            return;
        }
        boolean ctrl = Screen.hasControlDown();
        if (ctrl && key == InputConstants.KEY_A) {
            anchor = 0;
            cursor = text.length();
            return;
        }
        if (ctrl && key == InputConstants.KEY_C) {
            Minecraft.getInstance().keyboardHandler.setClipboard(selected());
            return;
        }
        if (ctrl && key == InputConstants.KEY_X) {
            Minecraft.getInstance().keyboardHandler.setClipboard(selected());
            edit("");
            return;
        }
        if (ctrl && key == InputConstants.KEY_V) {
            edit(SharedConstants.filterText(Minecraft.getInstance().keyboardHandler.getClipboard()));
            return;
        }
        navigate(key, ctrl);
    }

    private void navigate(int key, boolean ctrl) {
        if (key == InputConstants.KEY_BACKSPACE || key == InputConstants.KEY_DELETE) {
            if (cursor == anchor) { anchor = step(cursor, key == InputConstants.KEY_BACKSPACE ? -1 : 1, ctrl); }
            edit("");
            return;
        }
        int target;
        if (key == InputConstants.KEY_LEFT) { target = cursor != anchor && !Screen.hasShiftDown() && !ctrl ? Math.min(cursor, anchor) : step(cursor, -1, ctrl); }
        else if (key == InputConstants.KEY_RIGHT) { target = cursor != anchor && !Screen.hasShiftDown() && !ctrl ? Math.max(cursor, anchor) : step(cursor, 1, ctrl); }
        else if (key == InputConstants.KEY_HOME) { target = 0; }
        else if (key == InputConstants.KEY_END) { target = text.length(); }
        else { return; }
        cursor = target;
        if (!Screen.hasShiftDown()) { anchor = target; }
    }

    private int step(int from, int dir, boolean word) {
        int pos = from + dir;
        if (word) {
            pos = from;
            while (pos + dir >= 0 && pos + dir <= text.length() && text.charAt(dir > 0 ? pos : pos - 1) == ' ') { pos += dir; }
            while (pos + dir >= 0 && pos + dir <= text.length() && text.charAt(dir > 0 ? pos : pos - 1) != ' ') { pos += dir; }
        }
        return Math.max(0, Math.min(text.length(), pos));
    }

    private String selected() { return text.substring(Math.min(cursor, anchor), Math.max(cursor, anchor)); }

    private void edit(String insert) {
        String before = text;
        int from = Math.min(cursor, anchor);
        int to = Math.max(cursor, anchor);
        String head = text.substring(0, from);
        String tail = text.substring(to);
        int room = MAX_LENGTH - head.length() - tail.length();
        String added = insert.length() > room ? insert.substring(0, Math.max(0, room)) : insert;
        text = head + added + tail;
        cursor = from + added.length();
        anchor = cursor;
        if (!text.equals(before)) { listener.changed(text); }
    }

    public boolean focused() { return focused; }

    public void focus(boolean f) { focused = f; }

    public String text() { return text; }

    public void setText(String s) {
        text = s.length() > MAX_LENGTH ? s.substring(0, MAX_LENGTH) : s;
        cursor = text.length();
        anchor = cursor;
        offset = 0;
    }

    public void listener(Listener l) { listener = l; }

    private static boolean overClear(int x, int y, double mouseX, double mouseY) { return BarInput.inside(mouseX, mouseY, x + CLEAR_X, y + CLEAR_Y, CLEAR_SIZE, CLEAR_SIZE); }

    public interface Listener {
        void changed(String text);

        void submit(String text);
    }
}
