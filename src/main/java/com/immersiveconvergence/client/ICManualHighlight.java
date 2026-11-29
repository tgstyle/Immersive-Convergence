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
        for (int[] corner : CORNERS) { consumer.addVertex(matrix, corner[0] == 0 ? LO : HI, corner[1] == 0 ? LO : HI, corner[2] == 0 ? LO : HI).setColor(RED, GREEN, BLUE, VOLUME_ALPHA); }
        stack.popPose();
    }

    private record Tint(VertexConsumer delegate) implements VertexConsumer {
        @Nonnull @Override public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Nonnull @Override public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            delegate.setColor((int)(red * RED), (int)(green * GREEN), (int)(blue * BLUE), alpha);
            return this;
        }

        @Nonnull @Override public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Nonnull @Override public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }

        @Nonnull @Override public VertexConsumer misc(@Nonnull VertexFormatElement element, @Nonnull int... rawData) {
            delegate.misc(element, rawData);
            return this;
        }
    }
}
