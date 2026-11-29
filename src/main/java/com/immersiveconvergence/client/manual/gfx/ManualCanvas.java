package com.immersiveconvergence.client.manual.gfx;

import com.immersiveconvergence.api.manual.client.ICCanvas;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ManualCanvas implements ICCanvas {
    private static final float MIN_FIT_SCALE = 2F / 3F;
    private final Minecraft mc;
    private GuiGraphics graphics;
    private List<String> pending = new ArrayList<>();
    private ItemStack pendingStack = ItemStack.EMPTY;

    public ManualCanvas(Minecraft mc) { this.mc = mc; }

    public void begin(GuiGraphics graphics) {
        this.graphics = graphics;
        graphics.pose().pushPose();
        pending = new ArrayList<>();
        pendingStack = ItemStack.EMPTY;
    }

    public GuiGraphics graphics() { return graphics; }

    public void reset() {
        graphics.pose().popPose();
        graphics.pose().pushPose();
    }

    public void end() {
        graphics.pose().popPose();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    public void drawTooltip(int mouseX, int mouseY) {
        if (!pendingStack.isEmpty()) { graphics.renderTooltip(font(), pendingStack, mouseX, mouseY); }
        else if (!pending.isEmpty()) {
            List<Component> lines = new ArrayList<>();
            for (String line : pending) { lines.add(Component.literal(line)); }
            graphics.renderTooltip(font(), lines, Optional.empty(), mouseX, mouseY);
        }
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    public int fontHeight() { return font().lineHeight; }

    public void drawCentered(String text, int centerX, int y, int color) { drawString(text, centerX - stringWidth(text) / 2, y, color); }

    public String trim(String text, int maxWidth) { return trim(font(), text, maxWidth); }

    public static String trim(Font font, String text, int maxWidth) {
        if (font.width(text) <= maxWidth) { return text; }
        return text.substring(0, font.getSplitter().formattedIndexByWidth(text, Math.max(0, maxWidth - font.width("...")), Style.EMPTY)) + "...";
    }

    public void drawScaled(String text, float x, float y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        drawString(text, 0, 0, color);
        graphics.pose().popPose();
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
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        drawItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    public void tooltip(ItemStack stack) { pendingStack = stack; }

    @Override
    public void drawTexture(ResourceLocation texture, int x, int y, int u, int v, int w, int h, int sheetW, int sheetH) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(texture, x, y, u, v, w, h, sheetW, sheetH);
    }

    @Override
    public void drawItem(ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    @Override
    public void drawItemDecorations(ItemStack stack, int x, int y) {
        graphics.renderItemDecorations(font(), stack, x, y);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    @Override
    public void drawString(String text, int x, int y, int color) { graphics.drawString(font(), text, x, y, color, false); }

    @Override
    public void drawWrapped(String text, int x, int y, int width, int color) { drawWrapped(text, x, y, width, color, Integer.MAX_VALUE); }

    public void drawWrapped(String text, int x, int y, int width, int color, int maxLines) {
        int lineY = y;
        List<FormattedCharSequence> lines = font().split(FormattedText.of(text), width);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            graphics.drawString(font(), lines.get(i), x, lineY, color, false);
            lineY += font().lineHeight;
        }
    }

    @Override
    public void fill(int x, int y, int w, int h, int argb) {
        graphics.fill(x, y, x + w, y + h, argb);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    @Override
    public void pushScissor(int x, int y, int w, int h) {
        Matrix4f matrix = graphics.pose().last().pose();
        float sx = matrix.m00();
        float sy = matrix.m11();
        float gx = matrix.m30() + x * sx;
        float gy = matrix.m31() + y * sy;
        graphics.enableScissor(Math.round(gx), Math.round(gy), Math.round(gx + w * sx), Math.round(gy + h * sy));
    }

    @Override
    public void popScissor() { graphics.disableScissor(); }

    @Override
    public void translate(float x, float y) { graphics.pose().translate(x, y, 0); }

    @Override
    public void scale(float factor) { graphics.pose().scale(factor, factor, 1); }

    @Override
    public int stringWidth(String text) { return font().width(text); }

    @Override
    public void tooltip(List<String> lines) { pending = new ArrayList<>(lines); }

    private Font font() { return mc.font; }
}
