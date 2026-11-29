package com.immersiveconvergence.common.items;

import com.immersiveconvergence.api.manual.ICManual;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

public class ManualItem extends Item {
    public ManualItem() { super(new Item.Properties().stacksTo(1)); }

    @Override @Nonnull public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) { ICManual.open(stack); }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
