package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.Region;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.core.manual.multiblock.ViewState;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class MaterialList {
    private static final int ROW_H = 9, BAR_W = 6, MIN_THUMB = 8, THUMB_H = 14, ICON = 8;
    private static final String ELLIPSIS = "...";

    private final List<ICManualMaterial> materials;
    private final ViewState state;
    private int width;

    public MaterialList(List<ICManualMaterial> materials, ViewState state) {
        this.materials = materials;
        this.state = state;
    }

    public int rows() { return materials.size(); }

    public void draw(ICCanvas canvas, SheetPainter painter, int x, int y, int w, int rowsVisible, int mouseX, int mouseY) {
        width = w;
        state.scrollMaterials(0, rows(), rowsVisible);
        int textW = textWidth(rowsVisible);
        for (int r = 0; r < Math.min(rowsVisible, rows()); r++) {
            int top = y + r * ROW_H;
            if (state.materialScroll() + r == state.highlight()) { painter.blit(ManualTextures.ROW_HOVER, x, top); }
            drawRow(canvas, materials.get(state.materialScroll() + r), x, top, textW);
        }
        if (rows() > rowsVisible) {
            painter.nineSlice(ManualTextures.SCROLLBAR_TRACK, x + w - BAR_W, y, BAR_W, rowsVisible * ROW_H);
            Region base = inThumb(x, y, mouseX, mouseY, rowsVisible) ? leftDown() ? ManualTextures.SCROLLBAR_THUMB_PRESSED : ManualTextures.SCROLLBAR_THUMB_HOVER : ManualTextures.SCROLLBAR_THUMB_NORMAL;
            drawThumb(painter, base, x + w - BAR_W, y + thumbTop(rowsVisible), thumbHeight(rowsVisible));
        }
    }

    public boolean click(int x, int y, int mouseX, int mouseY, int rowsVisible) {
        boolean onBar = rows() > rowsVisible && mouseX >= x + width - BAR_W && mouseX < x + width && mouseY >= y && mouseY < y + rowsVisible * ROW_H;
        if (onBar) {
            if (!inThumb(x, y, mouseX, mouseY, rowsVisible)) { state.scrollMaterials(mouseY < y + thumbTop(rowsVisible) ? -1 : 1, rows(), rowsVisible); }
            return true;
        }
        int index = indexAt(x, y, mouseX, mouseY, rowsVisible);
        if (index < 0) { return false; }
        state.highlight(index);
        return true;
    }

    public boolean scroll(int delta, int rowsVisible) {
        if (rows() <= rowsVisible) { return false; }
        state.scrollMaterials(delta, rows(), rowsVisible);
        return true;
    }

    public ItemStack hover(int x, int y, int mouseX, int mouseY, int rowsVisible) {
        int index = indexAt(x, y, mouseX, mouseY, rowsVisible);
        return index < 0 ? ItemStack.EMPTY : current(materials.get(index));
    }

    private void drawRow(ICCanvas canvas, ICManualMaterial material, int x, int top, int textW) {
        ItemStack stack = current(material);
        canvas.translate(x, top);
        canvas.scale(0.5F);
        canvas.drawItem(stack, 0, 0);
        canvas.scale(2.0F);
        canvas.translate(-x, -top);
        String count = material.count() + "x";
        int countX = x + ICON + 2;
        int nameX = countX + canvas.stringWidth(count) + 3;
        canvas.drawString(count, countX, top + 1, ManualColors.DIM);
        canvas.drawString(fit(canvas, stack.getHoverName().getString(), x + textW - nameX), nameX, top + 1, ManualColors.TEXT);
    }

    private void drawThumb(SheetPainter painter, Region base, int x, int y, int h) {
        int head = Math.min(THUMB_H / 2, h / 2);
        int tail = Math.min(THUMB_H / 2, h - head);
        painter.blit(sub(base, 0, head), x, y);
        painter.blit(sub(base, THUMB_H - tail, tail), x, y + h - tail);
        painter.tile(sub(base, THUMB_H / 2, 1), x, y + head, BAR_W, h - head - tail);
    }

    private int textWidth(int rowsVisible) { return width - (rows() > rowsVisible ? BAR_W + 1 : 0); }

    private int indexAt(int x, int y, int mouseX, int mouseY, int rowsVisible) {
        int row = (mouseY - y) / ROW_H;
        if (mouseX < x || mouseX >= x + textWidth(rowsVisible) || mouseY < y || row >= Math.min(rowsVisible, rows())) { return -1; }
        return state.materialScroll() + row;
    }

    private int thumbHeight(int rowsVisible) {
        int trackH = rowsVisible * ROW_H;
        return Math.clamp((long) trackH * rowsVisible / rows(), Math.min(MIN_THUMB, trackH), trackH);
    }

    private int thumbTop(int rowsVisible) { return (rowsVisible * ROW_H - thumbHeight(rowsVisible)) * state.materialScroll() / (rows() - rowsVisible); }

    private boolean inThumb(int x, int y, int mouseX, int mouseY, int rowsVisible) {
        int top = y + thumbTop(rowsVisible);
        return mouseX >= x + width - BAR_W && mouseX < x + width && mouseY >= top && mouseY < top + thumbHeight(rowsVisible);
    }

    private static boolean leftDown() { return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS; }

    private static ItemStack current(ICManualMaterial material) {
        List<ItemStack> alternatives = material.alternatives();
        if (alternatives.isEmpty()) { return material.stack(); }
        return alternatives.get((int) (System.currentTimeMillis() / 1000L % alternatives.size()));
    }

    private static String fit(ICCanvas canvas, String text, int max) {
        if (canvas.stringWidth(text) <= max) { return text; }
        String cut = text;
        while (!cut.isEmpty() && canvas.stringWidth(cut + ELLIPSIS) > max) { cut = cut.substring(0, cut.length() - 1); }
        return cut + ELLIPSIS;
    }

    private static Region sub(Region base, int dy, int h) { return new Region(base.sheet(), base.sheetW(), base.sheetH(), base.u(), base.v() + dy, base.w(), h); }
}
