package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.multiblock.MultiblockRegistry;

import blusunrize.immersiveengineering.common.items.HammerItem.MultiblockRestriction;
import blusunrize.immersiveengineering.common.register.IEDataComponents;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class IEHammerForming {
    public static InteractionResult tryForm(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Direction side = context.getClickedFace();
        Direction multiblockSide = side.getAxis() == Direction.Axis.Y && player != null ? Direction.fromYRot(player.getYRot()).getOpposite() : side;
        MultiblockRestriction restriction = stack.getOrDefault(IEDataComponents.MULTIBLOCK_RESTRICTION, MultiblockRestriction.DEFAULT);
        Predicate<ResourceLocation> allowed = name -> restriction.allowed().map(list -> list.contains(name)).orElseGet(() -> restriction.forbidden().map(list -> !list.contains(name)).orElse(true));
        return MultiblockRegistry.formFirstMatching(context.getLevel(), context.getClickedPos(), multiblockSide, player, stack, allowed) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
