package com.immersiveconvergence.api.block;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ICItemSlab extends ICItemBlockBase {
    public ICItemSlab(Block block) { super(block); }

    @Override @Nonnull public EnumActionResult onItemUse(@Nonnull EntityPlayer player, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EnumHand hand, @Nonnull EnumFacing side, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        ICTileEntitySlab target = mergeTarget(world, pos, side, hitY, stack);
        if (target == null || !player.canPlayerEdit(target.getPos(), side, stack)) { return super.onItemUse(player, world, pos, hand, side, hitX, hitY, hitZ); }
        BlockPos at = target.getPos();
        if (!world.checkNoEntityCollision(Block.FULL_BLOCK_AABB.offset(at))) { return EnumActionResult.SUCCESS; }
        target.setSlabType(ICTileEntitySlab.DOUBLE);
        SoundType sound = block.getSoundType(world.getBlockState(at), world, at, player);
        world.playSound(player, at, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        if (!player.capabilities.isCreativeMode) { stack.shrink(1); }
        if (player instanceof EntityPlayerMP) { CriteriaTriggers.PLACED_BLOCK.trigger((EntityPlayerMP)player, at, stack); }
        return EnumActionResult.SUCCESS;
    }

    @SideOnly(Side.CLIENT) @Override public boolean canPlaceBlockOnSide(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull EnumFacing side, @Nonnull EntityPlayer player, @Nonnull ItemStack stack) { return true; }

    @Nullable private ICTileEntitySlab mergeTarget(World world, BlockPos pos, EnumFacing side, float hitY, ItemStack stack) {
        ICTileEntitySlab clicked = matching(world, pos, stack);
        if (side.getAxis().isVertical() && clicked != null) { return clicked.getSlabType() == (side == EnumFacing.UP ? ICTileEntitySlab.BOTTOM : ICTileEntitySlab.TOP) ? clicked : null; }
        ICTileEntitySlab adjacent = matching(world, pos.offset(side), stack);
        if (adjacent == null) { return null; }
        int type = adjacent.getSlabType();
        boolean fits = type == ICTileEntitySlab.BOTTOM && (side == EnumFacing.DOWN || hitY >= 0.5F) || type == ICTileEntitySlab.TOP && (side == EnumFacing.UP || hitY <= 0.5F);
        return fits ? adjacent : null;
    }

    @Nullable private ICTileEntitySlab matching(World world, BlockPos pos, ItemStack stack) {
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() != block || block.getMetaFromState(state) != stack.getMetadata()) { return null; }
        TileEntity tile = world.getTileEntity(pos);
        return tile instanceof ICTileEntitySlab ? (ICTileEntitySlab)tile : null;
    }
}
