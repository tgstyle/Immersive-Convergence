package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.ICManualHighlight;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public final class MultiblockRender {
    private static final float IE_BOX = 120.0F;

    private final FloatBuffer floats = BufferUtils.createFloatBuffer(16);
    private final IntBuffer ints = BufferUtils.createIntBuffer(16);
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final float[] lastModelview = new float[16];
    private final float[] lastProjection = new float[16];
    private final int[] lastViewport = new int[4];
    private final int[] scissor = new int[4];

    public float[] lastModelview() { return lastModelview; }

    public float[] lastProjection() { return lastProjection; }

    public int[] lastViewport() { return lastViewport; }

    public void draw(StructureAccess access, ViewState state, ICManualMultiblock mb, int x, int y, int w, int h, @Nullable ICManualMaterial highlighted) {
        int sizeX = mb.sizeX();
        int sizeY = mb.sizeY();
        int sizeZ = mb.sizeZ();
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) { return; }
        ICMultiblock wrapped = mb instanceof ICMultiblockAdapter.Adapted ? ((ICMultiblockAdapter.Adapted)mb).wrapped() : null;
        boolean scissorWasOn = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        boolean depthWasOn = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        if (scissorWasOn) {
            ints.clear();
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, ints);
            ints.get(scissor);
        }
        int stackDepth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
        boolean openBuffer = false;
        try {
            applyScissor(x, y, w, h, scissorWasOn);
            GlStateManager.enableDepth();
            GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
            float zoomFit = mb.scale() * Math.min(w, h) / IE_BOX * state.zoom();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            RenderHelper.disableStandardItemLighting();
            GlStateManager.translate(x + w / 2.0F, y + h / 2.0F, Math.max(sizeX, Math.max(sizeY, sizeZ)));
            GlStateManager.scale(zoomFit, -zoomFit, 1.0F);
            GlStateManager.rotate(state.pitch(), 1, 0, 0);
            GlStateManager.rotate(90.0F + state.yaw(), 0, 1, 0);
            GlStateManager.translate(sizeX / -2.0F, sizeY / -2.0F, sizeZ / -2.0F);
            GlStateManager.disableLighting();
            GlStateManager.shadeModel(Minecraft.isAmbientOcclusionEnabled() ? GL11.GL_SMOOTH : GL11.GL_FLAT);
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            capture();
            if (state.formed() && wrapped != null && wrapped.canRenderFormedStructure()) {
                wrapped.renderFormedStructure();
            } else {
                BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder buffer = tessellator.getBuffer();
                int counted = 0;
                BlockPos trigger = mb.triggerPos();
                boolean volume = false;
                access.view(state, highlighted);
                for (int by = 0; by < sizeY; by++) {
                    for (int bx = 0; bx < sizeX; bx++) {
                        for (int bz = 0; bz < sizeZ; bz++) {
                            pos.setPos(bx, by, bz);
                            IBlockState blockState = access.structureState(pos);
                            if (blockState.getBlock() == Blocks.AIR) { continue; }
                            ItemStack stack = mb.stackAt(bx, by, bz);
                            int iterator = counted++;
                            if (access.hidden(bx, by, bz)) { continue; }
                            boolean isTrigger = trigger != null && trigger.getX() == bx && trigger.getY() == by && trigger.getZ() == bz;
                            if (isTrigger && !blockState.isFullCube()) { volume = true; }
                            if (wrapped != null) {
                                boolean overwritten;
                                GlStateManager.translate(bx, by, bz);
                                if (isTrigger) { ICManualHighlight.set(true); }
                                try { overwritten = wrapped.overwriteBlockRender(stack, iterator); }
                                finally {
                                    if (isTrigger) { ICManualHighlight.set(false); }
                                    GlStateManager.translate(-bx, -by, -bz);
                                }
                                if (overwritten) {
                                    if (isTrigger) { volume = true; }
                                    continue;
                                }
                            }
                            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
                            openBuffer = true;
                            int before = buffer.getVertexCount();
                            dispatcher.renderBlock(blockState, pos, access, buffer);
                            if (isTrigger) { ICManualHighlight.tint(buffer, buffer.getVertexCount() - before); }
                            tessellator.draw();
                            openBuffer = false;
                        }
                    }
                }
                if (volume) { ICManualHighlight.drawVolume(trigger); }
            }
            GlStateManager.popMatrix();
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableRescaleNormal();
        } catch (Exception e) {
            ICLogger.error(e);
        }
        if (openBuffer) {
            try { Tessellator.getInstance().draw(); } catch (Exception ignored) { }
        }
        for (int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH); depth > stackDepth; depth--) { GlStateManager.popMatrix(); }
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
        if (!depthWasOn) { GlStateManager.disableDepth(); }
        if (scissorWasOn) {
            GL11.glScissor(scissor[0], scissor[1], scissor[2], scissor[3]);
        } else {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    private void applyScissor(int x, int y, int w, int h, boolean outer) {
        floats.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, floats);
        float sx = floats.get(0);
        float sy = floats.get(5);
        float gx = floats.get(12) + x * sx;
        float gy = floats.get(13) + y * sy;
        Minecraft mc = Minecraft.getMinecraft();
        int factor = new ScaledResolution(mc).getScaleFactor();
        int left = Math.round(gx * factor);
        int right = Math.round((gx + w * sx) * factor);
        int bottom = mc.displayHeight - Math.round((gy + h * sy) * factor);
        int top = mc.displayHeight - Math.round(gy * factor);
        if (outer) {
            left = Math.max(left, scissor[0]);
            bottom = Math.max(bottom, scissor[1]);
            right = Math.min(right, scissor[0] + scissor[2]);
            top = Math.min(top, scissor[1] + scissor[3]);
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, bottom, Math.max(0, right - left), Math.max(0, top - bottom));
    }

    private void capture() {
        floats.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, floats);
        floats.get(lastModelview);
        floats.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, floats);
        floats.get(lastProjection);
        ints.clear();
        GL11.glGetInteger(GL11.GL_VIEWPORT, ints);
        ints.get(lastViewport);
    }
}
