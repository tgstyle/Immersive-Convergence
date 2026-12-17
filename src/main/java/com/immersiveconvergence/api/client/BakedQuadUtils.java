package com.immersiveconvergence.api.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;

public class BakedQuadUtils {
    private static final int RETEXTURE_STRIDE = DefaultVertexFormat.BLOCK.getVertexSize() / 4;
    private static final int RETEXTURE_UV = 4;
    private static final float RETEXTURE_SHEET = 64.0F;
    private static final float RETEXTURE_TILE = 16.0F;

    public static BakedQuad retexture(BakedQuad quad, int[] source, TextureAtlasSprite sprite, int[] target) {
        TextureAtlasSprite from = quad.getSprite();
        float size = sprite == from ? RETEXTURE_SHEET : RETEXTURE_TILE;
        int[] data = quad.getVertices().clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            int at = vertex * RETEXTURE_STRIDE + RETEXTURE_UV;
            float x = from.getUOffset(Float.intBitsToFloat(data[at])) * RETEXTURE_SHEET - source[0] + target[0];
            float y = from.getVOffset(Float.intBitsToFloat(data[at + 1])) * RETEXTURE_SHEET - source[1] + target[1];
            data[at] = Float.floatToRawIntBits(sprite.getU(x / size));
            data[at + 1] = Float.floatToRawIntBits(sprite.getV(y / size));
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getDirection(), sprite, quad.isShade(), quad.hasAmbientOcclusion());
    }

    public static BakedQuad createBakedQuad(Vec3[] vertices, Direction facing, TextureAtlasSprite sprite, double[] uvs, float[] colour, boolean invert) {
        ITBakedQuadBuilder builder = new ITBakedQuadBuilder();
        Vec3i normalInt = facing.getNormal();
        Vec3 faceNormal = new Vec3(normalInt.getX(), normalInt.getY(), normalInt.getZ());
        int vId = invert ? 3 : 0;
        int u = vId > 1 ? 2 : 0;
        builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[1], sprite, colour, 1.0F);
        vId = invert ? 2 : 1;
        builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[3], sprite, colour, 1.0F);
        vId = invert ? 1 : 2;
        u = vId > 1 ? 2 : 0;
        builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[3], sprite, colour, 1.0F);
        vId = invert ? 0 : 3;
        builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[1], sprite, colour, 1.0F);
        return builder.bake(-1, facing, sprite, true);
    }

    public static BakedQuad reverseOrder(BakedQuad in) {
        int[] oldData = in.getVertices();
        int[] newData = new int[oldData.length];
        int vertexLength = oldData.length / 4;
        for (int i = 0; i < 4; ++i) { System.arraycopy(oldData, i * vertexLength, newData, (3 - i) * vertexLength, vertexLength); }
        return new BakedQuad(newData, in.getTintIndex(), in.getDirection(), in.getSprite(), in.isShade());
    }

    public static class ITBakedQuadBuilder {
        public static final VertexFormat FORMAT = DefaultVertexFormat.BLOCK;
        private static final int INTS_PER_VERTEX = FORMAT.getVertexSize() / 4;
        private static final int POS_OFFSET = getOffset(VertexFormatElement.POSITION) / 4;
        private static final int COLOR_OFFSET = getOffset(VertexFormatElement.COLOR) / 4;
        private static final int UV_OFFSET = getOffset(VertexFormatElement.UV) / 4;
        private static final int LIGHTMAP_OFFSET = getOffset(VertexFormatElement.UV2) / 4;
        private static final int NORMAL_OFFSET = getOffset(VertexFormatElement.NORMAL) / 4;

        private static int getOffset(VertexFormatElement element) {
            int off = 0;
            for (VertexFormatElement e : FORMAT.getElements()) {
                if (e == element) { return off; }
                off += e.byteSize();
            }
            throw new IllegalStateException("Element not found: " + element);
        }

        private int nextVertex = 0;
        private final int[] data = new int[INTS_PER_VERTEX * 4];

        public void putVertexData(Vec3 pos, Vec3 faceNormal, double u, double v, TextureAtlasSprite sprite, float[] colour, float alpha) {
            int base = nextVertex * INTS_PER_VERTEX;

            data[base + POS_OFFSET]     = Float.floatToIntBits((float) pos.x);
            data[base + POS_OFFSET + 1] = Float.floatToIntBits((float) pos.y);
            data[base + POS_OFFSET + 2] = Float.floatToIntBits((float) pos.z);

            data[base + COLOR_OFFSET] = (int)(colour[0] * 255) |
                    ((int)(colour[1] * 255) << 8) |
                    ((int)(colour[2] * 255) << 16) |
                    ((int)(colour[3] * alpha * 255) << 24);

            data[base + UV_OFFSET]     = Float.floatToIntBits(sprite.getU((float) (u / 16)));
            data[base + UV_OFFSET + 1] = Float.floatToIntBits(sprite.getV((float) (v / 16)));

            data[base + LIGHTMAP_OFFSET] = 0;

            int normalPacked = ((int)(faceNormal.x * 127) & 0xFF) |
                    (((int)(faceNormal.y * 127) & 0xFF) << 8) |
                    (((int)(faceNormal.z * 127) & 0xFF) << 16);
            data[base + NORMAL_OFFSET] = normalPacked;

            ++nextVertex;
        }

        public BakedQuad bake(int tint, Direction side, TextureAtlasSprite texture, boolean shade) { return new BakedQuad(data, tint, side, texture, shade); }
    }
}
