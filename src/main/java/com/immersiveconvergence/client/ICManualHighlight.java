package com.immersiveconvergence.client;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

public final class ICManualHighlight {
    public static final float RED = 1f;
    public static final float GREEN = 0.45f;
    public static final float BLUE = 0.45f;
    public static final float VOLUME_ALPHA = 0.3f;
    public static final float OVERWRITE_BRIGHTNESS = 0.75f;
    private static final float LO = -0.002f;
    private static final float HI = 1.002f;
    private static boolean active;

    private ICManualHighlight() {}

    public static void set(boolean value) { active = value; }

    public static boolean isActive() { return active; }

    public static void tint(BufferBuilder buffer, int vertices) {
        for (int i = 1; i <= vertices; i++) { buffer.putColorMultiplier(RED, GREEN, BLUE, i); }
    }

    public static void drawVolume(BlockPos cell) {
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean texture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(cell.getX(), cell.getY(), cell.getZ());
            GlStateManager.disableTexture2D();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            vertex(buffer, LO, LO, LO);
            vertex(buffer, HI, LO, LO);
            vertex(buffer, HI, LO, HI);
            vertex(buffer, LO, LO, HI);
            vertex(buffer, LO, HI, HI);
            vertex(buffer, HI, HI, HI);
            vertex(buffer, HI, HI, LO);
            vertex(buffer, LO, HI, LO);
            vertex(buffer, LO, LO, LO);
            vertex(buffer, LO, HI, LO);
            vertex(buffer, HI, HI, LO);
            vertex(buffer, HI, LO, LO);
            vertex(buffer, HI, LO, HI);
            vertex(buffer, HI, HI, HI);
            vertex(buffer, LO, HI, HI);
            vertex(buffer, LO, LO, HI);
            vertex(buffer, LO, LO, LO);
            vertex(buffer, LO, LO, HI);
            vertex(buffer, LO, HI, HI);
            vertex(buffer, LO, HI, LO);
            vertex(buffer, HI, LO, HI);
            vertex(buffer, HI, LO, LO);
            vertex(buffer, HI, HI, LO);
            vertex(buffer, HI, HI, HI);
            tessellator.draw();
        } finally {
            GlStateManager.depthMask(depthMask);
            if (cull) { GlStateManager.enableCull(); }
            if (!blend) { GlStateManager.disableBlend(); }
            if (texture) { GlStateManager.enableTexture2D(); }
            GlStateManager.popMatrix();
        }
    }

    private static void vertex(BufferBuilder buffer, float x, float y, float z) { buffer.pos(x, y, z).color(RED, GREEN, BLUE, VOLUME_ALPHA).endVertex(); }
}
