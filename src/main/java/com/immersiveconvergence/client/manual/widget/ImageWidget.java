package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.Region;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.ImageLayout;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class ImageWidget implements ICManualWidget {
    private static final String DEFAULT_NAMESPACE = "immersiveconvergence";
    private static final int PAGE_WIDTH = 116;
    private static final int BORDER = 3;
    private static final int CAPTION_GAP = 3;

    private final WidgetSyntax syntax;
    private ImageLayout layout;
    private ResourceLocation texture;
    private Boolean missing;
    private int lineHeight;

    private ImageWidget(WidgetSyntax syntax) { this.syntax = syntax; }

    @Override public int height(ICLayout page) { return layout(page).height(); }

    @Override public void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial) {
        if (layout == null) { return; }
        int frameW = layout.drawW() + 2 * BORDER;
        int frameH = layout.drawH() + 2 * BORDER;
        int frameX = x + (PAGE_WIDTH - frameW) / 2;
        nineSlice(canvas, frameX, y, frameW, frameH);
        if (isMissing()) { drawMissing(canvas, frameX + BORDER, y + BORDER); }
        else { canvas.drawTexture(texture, frameX + BORDER, y + BORDER, 0, 0, layout.drawW(), layout.drawH(), layout.drawW(), layout.drawH()); }
        int lineY = y + frameH + CAPTION_GAP;
        for (String line : layout.captionLines()) {
            canvas.drawString(line, x + (PAGE_WIDTH - canvas.stringWidth(line)) / 2, lineY, ManualColors.DIM);
            lineY += lineHeight;
        }
    }

    private ImageLayout layout(ICLayout page) {
        if (layout == null) {
            layout = ImageLayout.of(syntax, DEFAULT_NAMESPACE, page::textWidth);
            texture = ResourceLocation.tryParse(layout.texture());
            lineHeight = page.lineHeight();
        }
        return layout;
    }

    private boolean isMissing() {
        if (missing == null) { missing = !load(); }
        return missing;
    }

    private boolean load() {
        if (texture == null) { return false; }
        Minecraft mc = Minecraft.getInstance();
        TextureManager textures = mc.getTextureManager();
        if (textures.getTexture(texture, MissingTextureAtlasSprite.getTexture()) != MissingTextureAtlasSprite.getTexture()) { return true; }
        Optional<Resource> resource = mc.getResourceManager().getResource(texture);
        if (resource.isEmpty()) { return false; }
        try (InputStream stream = resource.get().open()) {
            textures.register(texture, new DynamicTexture(NativeImage.read(stream)));
            return true;
        }
        catch (IOException | RuntimeException e) { return false; }
    }

    private void drawMissing(ICCanvas canvas, int x, int y) {
        canvas.pushScissor(x, y, layout.drawW(), layout.drawH());
        canvas.drawString(I18n.get("manual.widget.image.missing"), x + 2, y + 2, ManualColors.DEAD);
        canvas.drawWrapped(layout.texture(), x + 2, y + 2 + lineHeight, layout.drawW() - 4, ManualColors.DIM);
        canvas.popScissor();
    }

    private static void nineSlice(ICCanvas canvas, int x, int y, int w, int h) {
        Region r = ManualTextures.IMAGE_FRAME;
        int b = r.border();
        int cw = r.w() - 2 * b;
        int ch = r.h() - 2 * b;
        int right = r.u() + r.w() - b;
        int bottom = r.v() + r.h() - b;
        for (int dy = 0; dy < h - 2 * b; dy += ch) {
            int ph = Math.min(ch, h - 2 * b - dy);
            piece(canvas, r, r.u(), r.v() + b, b, ph, x, y + b + dy);
            piece(canvas, r, right, r.v() + b, b, ph, x + w - b, y + b + dy);
        }
        for (int dx = 0; dx < w - 2 * b; dx += cw) {
            int pw = Math.min(cw, w - 2 * b - dx);
            piece(canvas, r, r.u() + b, r.v(), pw, b, x + b + dx, y);
            piece(canvas, r, r.u() + b, bottom, pw, b, x + b + dx, y + h - b);
        }
        piece(canvas, r, r.u(), r.v(), b, b, x, y);
        piece(canvas, r, right, r.v(), b, b, x + w - b, y);
        piece(canvas, r, r.u(), bottom, b, b, x, y + h - b);
        piece(canvas, r, right, bottom, b, b, x + w - b, y + h - b);
    }

    private static void piece(ICCanvas canvas, Region r, int u, int v, int w, int h, int x, int y) { canvas.drawTexture(r.sheet(), x, y, u, v, w, h, r.sheetW(), r.sheetH()); }

    public static final class Type implements ICManualWidgetType {
        @Override public String id() { return "image"; }

        @Override public ICManualWidget parse(String args) { return new ImageWidget(WidgetSyntax.parse("image " + args)); }
    }
}
