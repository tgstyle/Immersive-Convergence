package com.immersiveconvergence.mixin.integration.immersiveengineering.api;

import com.immersiveconvergence.api.multiblock.TemplateMultiblock;
import com.immersiveconvergence.client.ICManualHighlight;
import com.immersiveconvergence.core.integration.immersiveengineering.IEMultiblockRegistry;

import blusunrize.immersiveengineering.api.ManualPageMultiblock;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ManualPageMultiblock.class, remap = false) public abstract class MixinManualPageMultiblock {
    @Shadow IMultiblock multiblock;
    @Unique private final List<BlockPos> immersiveconvergence$pendingVolumes = new ArrayList<>();

    @Redirect(method = "renderPage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/BlockRendererDispatcher;renderBlock(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/BufferBuilder;)Z", remap = true), remap = false) private boolean highlightTriggerBlock(BlockRendererDispatcher dispatcher, IBlockState state, BlockPos pos, IBlockAccess blockAccess, BufferBuilder bufferBuilderIn) {
        int before = bufferBuilderIn.getVertexCount();
        boolean rendered = dispatcher.renderBlock(state, pos, blockAccess, bufferBuilderIn);
        if (rendered && immersiveconvergence$isTrigger(pos)) {
            ICManualHighlight.tint(bufferBuilderIn, bufferBuilderIn.getVertexCount() - before);
            if (!state.isFullCube()) { immersiveconvergence$pendingVolumes.add(pos); }
        }
        return rendered;
    }

    @Redirect(method = "renderPage", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/MultiblockHandler$IMultiblock;overwriteBlockRender(Lnet/minecraft/item/ItemStack;I)Z"), remap = false) private boolean highlightOverwrittenBlock(IMultiblock target, ItemStack stack, int iterator) {
        boolean trigger = immersiveconvergence$isTriggerIndex(iterator);
        if (trigger) { ICManualHighlight.set(true); }
        boolean overwritten;
        try { overwritten = target.overwriteBlockRender(stack, iterator); }
        finally { if (trigger) { ICManualHighlight.set(false); } }
        if (trigger && overwritten) {
            TemplateMultiblock template = immersiveconvergence$template();
            BlockPos cell = template == null ? null : template.primaryTrigger();
            if (cell != null) { immersiveconvergence$pendingVolumes.add(new BlockPos(cell.getZ(), cell.getY(), cell.getX())); }
        }
        return overwritten;
    }

    @Inject(method = "renderPage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;popMatrix()V", ordinal = 0, remap = true), remap = false) private void drawTriggerVolumes(CallbackInfo ci) {
        if (immersiveconvergence$pendingVolumes.isEmpty()) { return; }
        for (BlockPos cell : immersiveconvergence$pendingVolumes) { ICManualHighlight.drawVolume(cell); }
        immersiveconvergence$pendingVolumes.clear();
    }

    @Unique private boolean immersiveconvergence$isTriggerIndex(int iterator) {
        TemplateMultiblock template = immersiveconvergence$template();
        return template != null && template.primaryTriggerRenderIndex() == iterator;
    }

    @Unique private boolean immersiveconvergence$isTrigger(BlockPos pos) {
        TemplateMultiblock template = immersiveconvergence$template();
        BlockPos trigger = template == null ? null : template.primaryTrigger();
        return trigger != null && pos.getX() == trigger.getZ() && pos.getY() == trigger.getY() && pos.getZ() == trigger.getX();
    }

    @Unique private TemplateMultiblock immersiveconvergence$template() {
        if (multiblock == null) { return null; }
        if (multiblock instanceof TemplateMultiblock) { return (TemplateMultiblock)multiblock; }
        return IEMultiblockRegistry.get(multiblock.getUniqueName());
    }
}
