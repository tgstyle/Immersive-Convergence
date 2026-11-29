package com.immersiveconvergence.client.manual.gfx;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class ManualCanvas implements ICCanvas {
    private static final float MIN_FIT_SCALE = 2F / 3F;
    private final Minecraft mc;
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private List<String> pending = new ArrayList<>();

    public ManualCanvas(Minecraft mc) {
        this.mc = mc;
    }

    public void begin() {
        GlStateManager.pushMatrix();
        scissors.clear();
        pending = new ArrayList<>();
    }

    public void reset() {
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
    }

    public void end() {
        GlStateManager.popMatrix();
        scissors.clear();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.disableBlend();
        GlStateManager.disableLighting();
    }

    public void drawTooltip(int mouseX, int mouseY, int screenW, int screenH) {
        if (pending.isEmpty()) {
            return;
        }
        GuiUtils.drawHoveringText(pending, mouseX, mouseY, screenW, screenH, -1, font());
        GlStateManager.disableLighting();
        GlStateManager.color(1, 1, 1, 1);
    }

    public int fontHeight() {
        return font().FONT_HEIGHT;
    }

    public void drawCentered(String text, int centerX, int y, int color) {
        drawString(text, centerX - stringWidth(text) / 2, y, color);
    }

    public String trim(String text, int maxWidth) {
        if (stringWidth(text) <= maxWidth) {
            return text;
        }
        return font().trimStringToWidth(text, Math.max(0, maxWidth - stringWidth("..."))) + "...";
    }

    public void drawScaled(String text, float x, float y, float scale, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        drawString(text, 0, 0, color);
        GlStateManager.popMatrix();
    }

    public boolean drawFitted(String text, int x, int y, int width, int color) { return drawFitted(text, x, y, width, color, false); }

    public void drawFittedCentered(String text, int centerX, int y, int width, int color) { drawFitted(text, centerX, y, width, color, true); }

    private boolean drawFitted(String text, int anchor, int y, int width, int color, boolean centered) {
        int full = stringWidth(text);
        float scale = 1F;
        String shown = text;
        boolean trimmed = false;
        if (full > width) {
            scale = Math.max(MIN_FIT_SCALE, (float) width / full);
            if (full * scale > width + 0.01F) {
                shown = trim(text, (int) (width / scale));
                trimmed = true;
            }
        }
        if (scale == 1F) {
            drawString(shown, centered ? anchor - full / 2 : anchor, y, color);
            return false;
        }
        float drawnWidth = stringWidth(shown) * scale;
        drawScaled(shown, centered ? anchor - drawnWidth / 2F : anchor, y + fontHeight() * (1F - scale) / 2F, scale, color);
        return trimmed;
    }

    public void drawItemScaled(ItemStack stack, int x, int y, float scale) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        drawItem(stack, 0, 0);
        GlStateManager.popMatrix();
    }

    @Override
    public void drawTexture(ResourceLocation texture, int x, int y, int u, int v, int w, int h, int sheetW, int sheetH) {
        mc.getTextureManager().bindTexture(texture);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        Gui.drawModalRectWithCustomSizedTexture(x, y, u, v, w, h, sheetW, sheetH);
    }

    @Override
    public void drawItem(ItemStack stack, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void drawString(String text, int x, int y, int color) {
        font().drawString(text, x, y, color, false);
    }

    @Override
    public void drawWrapped(String text, int x, int y, int width, int color) { drawWrapped(text, x, y, width, color, Integer.MAX_VALUE); }

    public void drawWrapped(String text, int x, int y, int width, int color, int maxLines) {
        int lineY = y;
        List<String> lines = font().listFormattedStringToWidth(text, width);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            font().drawString(lines.get(i), x, lineY, color, false);
            lineY += font().FONT_HEIGHT;
        }
    }

    @Override
    public void fill(int x, int y, int w, int h, int argb) {
        Gui.drawRect(x, y, x + w, y + h, argb);
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void pushScissor(int x, int y, int w, int h) {
        matrix.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, matrix);
        float sx = matrix.get(0);
        float sy = matrix.get(5);
        float gx = matrix.get(12) + x * sx;
        float gy = matrix.get(13) + y * sy;
        int factor = new ScaledResolution(mc).getScaleFactor();
        int left = Math.round(gx * factor);
        int right = Math.round((gx + w * sx) * factor);
        int bottom = mc.displayHeight - Math.round((gy + h * sy) * factor);
        int top = mc.displayHeight - Math.round(gy * factor);
        int[] rect = {left, bottom, right, top};
        int[] outer = scissors.peek();
        if (outer != null) {
            rect[0] = Math.max(rect[0], outer[0]);
            rect[1] = Math.max(rect[1], outer[1]);
            rect[2] = Math.min(rect[2], outer[2]);
            rect[3] = Math.min(rect[3], outer[3]);
        }
        rect[2] = Math.max(rect[2], rect[0]);
        rect[3] = Math.max(rect[3], rect[1]);
        scissors.push(rect);
        applyScissor(rect);
    }

    @Override
    public void popScissor() {
        scissors.pop();
        int[] outer = scissors.peek();
        if (outer == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            applyScissor(outer);
        }
    }

    @Override
    public void translate(float x, float y) {
        GlStateManager.translate(x, y, 0);
    }

    @Override
    public void scale(float factor) {
        GlStateManager.scale(factor, factor, 1);
    }

    @Override
    public int stringWidth(String text) {
        return font().getStringWidth(text);
    }

    @Override
    public void tooltip(List<String> lines) {
        pending = new ArrayList<>(lines);
    }

    private void applyScissor(int[] rect) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(rect[0], rect[1], rect[2] - rect[0], rect[3] - rect[1]);
    }

    private FontRenderer font() {
        return mc.fontRenderer;
    }
}
