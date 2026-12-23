package com.immersiveconvergence.api.client;

import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import com.immersiveconvergence.core.config.ICClientConfig;

import com.google.common.base.Preconditions;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormatElement.Type;
import com.mojang.blaze3d.vertex.VertexFormatElement.Usage;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix3fc;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class RenderUtils {
    private static final Vector4f[] quadCoords = new Vector4f[4];
    private static final Vector3f quadNormal = new Vector3f();
    private static final Vector3f quadSide2 = new Vector3f();
    private static final Long2ObjectOpenHashMap<CachedLight> lightCache = new Long2ObjectOpenHashMap<>();
    private static final BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
    private static final RandomSource doorRandom = RandomSource.create();
    private static final int LIGHT_REFRESH_TICKS = 4;
    private static final int LIGHT_CACHE_LIMIT = 256;
    private static CachedLight activeLight;
    private static final VertexFormat FORMAT = DefaultVertexFormat.BLOCK;
    private static final int VERTEX_SIZE = FORMAT.getIntegerSize();
    private static final int UV_OFFSET = findTextureOffset();
    private static final int POSITION_OFFSET = findPositionOffset();

    static {
        for (int i = 0; i < quadCoords.length; ++i) { quadCoords[i] = new Vector4f(); }
    }

    public static void renderModelTESRFancy(List<BakedQuad> quads, VertexConsumer renderer, PoseStack transform, Level world, BlockPos pos, boolean useCached, int color, int light) {
        if (ICClientConfig.disableFancyTESR) { renderModelTESRFast(quads, renderer, transform, -1, LevelRenderer.getLightColor(world, pos), OverlayTexture.NO_OVERLAY); }
        else {
            CachedLight cached = useCached ? activeLight : null;
            if (cached == null) { cached = refreshLight(world, pos); }
            activeLight = cached;
            int[] rgba = {255, 255, 255, 255};
            if (color >= 0) {
                rgba[0] = color >> 16 & 255;
                rgba[1] = color >> 8 & 255;
                rgba[2] = color & 255;
            }
            Matrix4fc positionTransform = transform.last().pose();
            Matrix3fc normalTransform = transform.last().normal();
            for (BakedQuad quad : quads) {
                int[] vData = quad.getVertices();
                for (int i = 0; i < 4; ++i) { quadCoords[i].set(Float.intBitsToFloat(vData[VERTEX_SIZE * i + POSITION_OFFSET]), Float.intBitsToFloat(vData[VERTEX_SIZE * i + POSITION_OFFSET + 1]), Float.intBitsToFloat(vData[VERTEX_SIZE * i + POSITION_OFFSET + 2]), 1.0F); }
                quadNormal.set(quadCoords[1].x, quadCoords[1].y, quadCoords[1].z);
                quadSide2.set(quadCoords[2].x, quadCoords[2].y, quadCoords[2].z);
                quadNormal.add(-quadCoords[3].x(), -quadCoords[3].y(), -quadCoords[3].z());
                quadSide2.add(-quadCoords[0].x(), -quadCoords[0].y(), -quadCoords[0].z());
                quadNormal.cross(quadSide2);
                quadNormal.normalize();
                int l1 = getLightValue(cached.brightness[1], cached.normalization[1], light & 255);
                int l2 = getLightValue(cached.brightness[0], cached.normalization[0], light >> 16 & 255);
                quadNormal.mul(normalTransform);
                for (int i = 0; i < 4; ++i) {
                    Vector4f vertexPos = quadCoords[i];
                    vertexPos.mul(positionTransform);
                    renderer.vertex(vertexPos.x(), vertexPos.y(), vertexPos.z(), rgba[0] / 255.0F, rgba[1] / 255.0F, rgba[2] / 255.0F, rgba[3] / 255.0F, Float.intBitsToFloat(vData[VERTEX_SIZE * i + UV_OFFSET]), Float.intBitsToFloat(vData[VERTEX_SIZE * i + UV_OFFSET + 1]), OverlayTexture.NO_OVERLAY, LightTexture.pack(l1 >> 4, l2 >> 4), quadNormal.x(), quadNormal.y(), quadNormal.z());
                }
            }
        }
    }

    private static int getLightValue(int[] neighbourBrightness, float[] normalizationFactors, int localBrightness) {
        byte type = 0;
        double sideBrightness;
        if (RenderUtils.quadNormal.x() > 0.0F) {
            sideBrightness = RenderUtils.quadNormal.x() * neighbourBrightness[5];
            type |= 1;
        }
        else { sideBrightness = -RenderUtils.quadNormal.x() * neighbourBrightness[4]; }
        if (RenderUtils.quadNormal.y() > 0.0F) {
            sideBrightness += RenderUtils.quadNormal.y() * neighbourBrightness[1];
            type |= 2;
        }
        else { sideBrightness += -RenderUtils.quadNormal.y() * neighbourBrightness[0]; }
        if (RenderUtils.quadNormal.z() > 0.0F) {
            sideBrightness += RenderUtils.quadNormal.z() * neighbourBrightness[3];
            type |= 4;
        }
        else { sideBrightness += -RenderUtils.quadNormal.z() * neighbourBrightness[2]; }
        return (int)((localBrightness + sideBrightness / normalizationFactors[type]) / 2.0F);
    }

    private static float scaledSquared(int val) { return val / 255.0F * (val / 255.0F); }

    private static CachedLight refreshLight(Level world, BlockPos pos) {
        long time = world.getGameTime();
        CachedLight cached = lightCache.get(pos.asLong());
        if (cached == null) {
            if (lightCache.size() >= LIGHT_CACHE_LIMIT) { lightCache.clear(); }
            cached = new CachedLight();
            lightCache.put(pos.asLong(), cached);
        }
        else if (time - cached.lastUpdate < LIGHT_REFRESH_TICKS) { return cached; }
        cached.lastUpdate = time;
        for (Direction f : DirectionUtils.VALUES) {
            int val = LevelRenderer.getLightColor(world, neighbourPos.setWithOffset(pos, f));
            cached.brightness[0][f.get3DDataValue()] = val >> 16 & 255;
            cached.brightness[1][f.get3DDataValue()] = val & 255;
        }
        for (int type = 0; type < 2; ++type) for (int i = 0; i < 8; ++i) { cached.normalization[type][i] = (float) Math.sqrt(computeSSquared(cached.brightness[type], i)); }
        return cached;
    }

    private static float computeSSquared(int[] brightness, int i) {
        float sSquared = 0.0F;
        if ((i & 1) != 0) { sSquared += scaledSquared(brightness[5]); }
        else { sSquared += scaledSquared(brightness[4]); }
        if ((i & 2) != 0) { sSquared += scaledSquared(brightness[1]); }
        else { sSquared += scaledSquared(brightness[0]); }
        if ((i & 4) != 0) { sSquared += scaledSquared(brightness[3]); }
        else { sSquared += scaledSquared(brightness[2]); }
        return sSquared;
    }

    private static final class CachedLight {
        final int[][] brightness = new int[2][6];
        final float[][] normalization = new float[2][8];
        long lastUpdate = Long.MIN_VALUE;
    }

    public static void renderModelTESRFast(List<BakedQuad> quads, VertexConsumer renderer, PoseStack transform, int color, int light, int overlay) {
        float red = 1.0F, green = 1.0F, blue = 1.0F;
        if (color >= 0) {
            red = (color >> 16 & 255) / 255.0F;
            green = (color >> 8 & 255) / 255.0F;
            blue = (color & 255) / 255.0F;
        }
        for (BakedQuad quad : quads) { renderer.putBulkData(transform.last(), quad, red, green, blue, light, overlay); }
    }

    @SuppressWarnings("unused") public static void drawDoor(StandaloneModel model, BlockPos pos, Level level, double pivotX, double pivotY, double pivotZ, float angle, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        pushSwing(poseStack, pivotX, pivotY, pivotZ, angle);
        renderModelTESRFancy(model.get().getQuads(null, null, doorRandom, ModelData.EMPTY, null), buffer.getBuffer(RenderType.cutout()), poseStack, level, pos, false, 0xffffff, packedLight);
        poseStack.popPose();
    }

    @SuppressWarnings("unused") public static void drawChamberItem(ItemStack stack, Level level, BlockPos pos, double x, double y, double z, float scale, boolean glow, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (stack.isEmpty()) { return; }
        int light = packedLight;
        if (glow) {
            float pulse = 0.5F + 0.5F * Mth.sin((level.getGameTime() + partialTicks) * 0.1F);
            int bright = (int) ((120.0F + 120.0F * pulse) / 16.0F);
            light = LightTexture.pack(bright, bright);
        }
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, (int) pos.asLong());
        poseStack.popPose();
    }

    public static void pushSwing(PoseStack poseStack, double x, double y, double z, float angle) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(-x, -y, -z);
    }

    @SuppressWarnings("unused") public static TextureAtlasSprite blockSprite(ResourceLocation name) { return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(name); }

    @SuppressWarnings("unused") public static void doubleSidedQuad(VertexConsumer consumer, PoseStack.Pose pose, float[][] quad) {
        for (int i = 0; i < 4; i++) { vertex(consumer, pose, quad[i]); }
        for (int i = 3; i >= 0; i--) { vertex(consumer, pose, quad[i]); }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float[] v) { consumer.vertex(pose.pose(), v[0], v[1], v[2]).color(255, 255, 255, 255).uv(v[3], v[4]).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex(); }

    private static int findOffset(Usage u) {
        int offset = 0;
        VertexFormatElement element;
        for (UnmodifiableIterator<VertexFormatElement> var4 = RenderUtils.FORMAT.getElements().iterator(); var4.hasNext(); offset += element.getByteSize()) {
            element = var4.next();
            assert element != null;
            if (element.getUsage() == u && element.getType() == Type.FLOAT) {
                Preconditions.checkState(offset % 4 == 0);
                return offset / 4;
            }
        }
        throw new IllegalStateException();
    }

    private static int findTextureOffset() { return findOffset(Usage.UV); }

    private static int findPositionOffset() { return findOffset(Usage.POSITION); }
}
