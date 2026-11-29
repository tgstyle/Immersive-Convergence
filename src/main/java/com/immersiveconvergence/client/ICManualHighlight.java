package com.immersiveconvergence.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;

import javax.annotation.Nonnull;

public final class ICManualHighlight {
    public static final float RED = 1f;
    public static final float GREEN = 0.45f;
    public static final float BLUE = 0.45f;
    public static final float VOLUME_ALPHA = 0.3f;
    private static final float LO = -0.002f;
    private static final float HI = 1.002f;
    private static final int[][] CORNERS = {
        {0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1},
        {0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0},
        {0, 0, 0}, {0, 1, 0}, {1, 1, 0}, {1, 0, 0},
        {1, 0, 1}, {1, 1, 1}, {0, 1, 1}, {0, 0, 1},
        {0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0},
        {1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}
    };

    private ICManualHighlight() {}

    public static VertexConsumer tint(VertexConsumer delegate) { return new Tint(delegate); }

    public static void drawVolume(PoseStack stack, MultiBufferSource buffers, BlockPos cell) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        stack.pushPose();
        stack.translate(cell.getX(), cell.getY(), cell.getZ());
        Matrix4f matrix = stack.last().pose();
        for (int[] corner : CORNERS) { consumer.vertex(matrix, corner[0] == 0 ? LO : HI, corner[1] == 0 ? LO : HI, corner[2] == 0 ? LO : HI).color(RED, GREEN, BLUE, VOLUME_ALPHA).endVertex(); }
        stack.popPose();
    }

    private record Tint(VertexConsumer delegate) implements VertexConsumer {
        @Nonnull @Override public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Nonnull @Override public VertexConsumer color(int red, int green, int blue, int alpha) {
            delegate.color((int)(red * RED), (int)(green * GREEN), (int)(blue * BLUE), alpha);
            return this;
        }

        @Nonnull @Override public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Nonnull @Override public VertexConsumer misc(@Nonnull VertexFormatElement element, @Nonnull int... rawData) {
            delegate.misc(element, rawData);
            return this;
        }

        @Override public void endVertex() { delegate.endVertex(); }

        @Override public void defaultColor(int red, int green, int blue, int alpha) { delegate.defaultColor(red, green, blue, alpha); }

        @Override public void unsetDefaultColor() { delegate.unsetDefaultColor(); }
    }
}
