package com.immersiveconvergence.common.items;

import com.immersiveconvergence.api.block.BlockContext;
import com.immersiveconvergence.api.block.ICItemBase;
import com.immersiveconvergence.api.manual.ICManual;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

public class ManualItem extends ICItemBase {
    public ManualItem(BlockContext context) { super(context, "manual", 1); }

    @Override @Nonnull public ActionResult<ItemStack> onItemRightClick(@Nonnull World world, @Nonnull EntityPlayer player, @Nonnull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (world.isRemote) { ICManual.open(stack); }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
