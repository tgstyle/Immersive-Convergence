package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.multiblock.MultiblockHandler.IMultiblock;
import com.immersiveconvergence.api.multiblock.client.ClientMultiblocks;
import com.immersiveconvergence.client.ICManualHighlight;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.slf4j.Logger;

import javax.annotation.Nullable;

public final class MultiblockRender {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float IE_BOX = 120.0F;

    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final Matrix4f lastModel = new Matrix4f();

    public Matrix4f lastModel() { return lastModel; }

    public void draw(ManualCanvas canvas, StructureAccess access, ViewState state, ICManualMultiblock mb, int x, int y, int w, int h, @Nullable ICManualMaterial highlighted) {
        int sizeX = mb.sizeX();
        int sizeY = mb.sizeY();
        int sizeZ = mb.sizeZ();
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) { return; }
        IMultiblock wrapped = mb instanceof ICMultiblockAdapter.Adapted adapted ? adapted.wrapped() : null;
        GuiGraphics graphics = canvas.graphics();
        PoseStack local = new PoseStack();
        transform(local, mb, state, x, y, w, h);
        lastModel.set(local.last().pose());
        graphics.flush();
        canvas.pushScissor(x, y, w, h);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        PoseStack stack = graphics.pose();
        stack.pushPose();
        try {
            RenderSystem.enableDepthTest();
            RenderSystem.clear(256, Minecraft.ON_OSX);
            transform(stack, mb, state, x, y, w, h);
            Lighting.setupFor3DItems();
            if (state.formed() && wrapped != null && ClientMultiblocks.get(wrapped).canRenderFormedStructure()) {
                ClientMultiblocks.get(wrapped).renderFormedStructure(stack, buffers);
            } else {
                drawBlocks(access, state, mb, highlighted, stack, buffers);
            }
            buffers.endBatch();
        } catch (RuntimeException e) {
            LOGGER.error("Multiblock preview failed", e);
        }
        stack.popPose();
        Lighting.setupForFlatItems();
        RenderSystem.clear(256, Minecraft.ON_OSX);
        canvas.popScissor();
    }

    private void drawBlocks(StructureAccess access, ViewState state, ICManualMultiblock mb, @Nullable ICManualMaterial highlighted, PoseStack stack, MultiBufferSource.BufferSource buffers) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        RandomSource random = RandomSource.create(42L);
        BlockPos trigger = state.formed() ? null : mb.triggerPos();
        boolean volume = false;
        access.view(state, highlighted);
        for (int by = 0; by < mb.sizeY(); by++) {
            for (int bx = 0; bx < mb.sizeX(); bx++) {
                for (int bz = 0; bz < mb.sizeZ(); bz++) {
                    pos.set(bx, by, bz);
                    BlockState blockState = access.structureState(pos);
                    if (blockState.isAir() || access.hidden(bx, by, bz)) { continue; }
                    boolean isTrigger = pos.equals(trigger);
                    if (isTrigger && !Block.isShapeFullBlock(blockState.getShape(access, pos))) { volume = true; }
                    BakedModel model = dispatcher.getBlockModel(blockState);
                    stack.pushPose();
                    stack.translate(bx, by, bz);
                    for (RenderType type : model.getRenderTypes(blockState, random, ModelData.EMPTY)) {
                        VertexConsumer consumer = buffers.getBuffer(type);
                        dispatcher.renderBatched(blockState, pos, access, stack, isTrigger ? ICManualHighlight.tint(consumer) : consumer, true, random, ModelData.EMPTY, type);
                    }
                    stack.popPose();
                }
            }
        }
        if (volume) {
            buffers.endBatch();
            ICManualHighlight.drawVolume(stack, buffers, trigger);
        }
    }

    private static void transform(PoseStack stack, ICManualMultiblock mb, ViewState state, int x, int y, int w, int h) {
        float zoomFit = mb.scale() * Math.min(w, h) / IE_BOX * state.zoom();
        stack.translate(x + w / 2.0F, y + h / 2.0F, Math.max(mb.sizeX(), Math.max(mb.sizeY(), mb.sizeZ())));
        stack.scale(zoomFit, -zoomFit, 1.0F);
        stack.mulPose(Axis.XP.rotationDegrees(state.pitch()));
        stack.mulPose(Axis.YP.rotationDegrees(90.0F + state.yaw()));
        stack.translate(mb.sizeX() / -2.0F, mb.sizeY() / -2.0F, mb.sizeZ() / -2.0F);
    }
}
