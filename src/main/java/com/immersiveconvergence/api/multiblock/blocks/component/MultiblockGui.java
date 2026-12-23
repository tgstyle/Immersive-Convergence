package com.immersiveconvergence.api.multiblock.blocks.component;

import com.immersiveconvergence.api.gui.MultiblockContainer;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public record MultiblockGui<S extends IMultiblockState>(MultiblockContainer<S, ?> menu) implements IMultiblockComponent<S> {
    public ItemInteractionResult click(IMultiblockContext<S> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        if (hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown()) { return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
        if (!isClient && ctx != null) { player.openMenu(this.menu.provide(ctx, posInMultiblock)); }
        return ItemInteractionResult.sidedSuccess(isClient);
    }
}
