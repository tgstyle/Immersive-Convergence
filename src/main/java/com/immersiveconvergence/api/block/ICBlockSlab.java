package com.immersiveconvergence.api.block;

import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeModContainer;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.Random;

public class ICBlockSlab<E extends Enum<E> & ICBlockBase.IBlockEnum> extends ICBlockBase<E> {
    private static final AxisAlignedBB BOTTOM_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.5D, 1.0D);
    private static final AxisAlignedBB TOP_BOX = new AxisAlignedBB(0.0D, 0.5D, 0.0D, 1.0D, 1.0D, 1.0D);
    private final ICSlabFamily<E> family;
    private final Kind kind;
    private final boolean opaque;

    public ICBlockSlab(ICSlabFamily<E> family, String name, Kind kind, Class<? extends ItemBlock> itemBlock) {
        super(family.full.context, name, family.full.getDefaultState().getMaterial(), PropertyEnum.create("type", family.types), itemBlock);
        this.family = family;
        this.kind = kind;
        this.opaque = family.full.getDefaultState().isOpaqueCube();
        if (kind != Kind.DOUBLE || !opaque) { setAllNotNormalBlock(); }
        if (!opaque) { this.lightOpacity = 0; }
        this.useNeighborBrightness = true;
    }

    public ICSlabFamily<E> getFamily() { return family; }

    public boolean isTop() { return kind == Kind.TOP; }

    public boolean isDouble() { return kind == Kind.DOUBLE; }

    private EnumFacing solidFace() { return kind == Kind.TOP ? EnumFacing.UP : EnumFacing.DOWN; }

    @Override @Nonnull public String getTranslationKey(ItemStack stack) {
        String subName = getStateFromMeta(stack.getItemDamage()).getValue(property).getName().toLowerCase(Locale.ROOT);
        return "tile." + context.modid + "." + family.bottom.name + "." + subName;
    }

    @SuppressWarnings("deprecation") @Override @Nonnull public AxisAlignedBB getBoundingBox(@Nonnull IBlockState state, @Nonnull IBlockAccess source, @Nonnull BlockPos pos) { return kind == Kind.DOUBLE ? FULL_BLOCK_AABB : kind == Kind.TOP ? TOP_BOX : BOTTOM_BOX; }

    @SuppressWarnings("deprecation") @Override public boolean isTopSolid(@Nonnull IBlockState state) { return kind != Kind.BOTTOM; }

    @SuppressWarnings("deprecation") @Override public boolean isSideSolid(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing side) { return kind == Kind.DOUBLE || side == solidFace(); }

    @SuppressWarnings("deprecation") @Override @Nonnull public BlockFaceShape getBlockFaceShape(@Nonnull IBlockAccess world, @Nonnull IBlockState state, @Nonnull BlockPos pos, @Nonnull EnumFacing face) { return kind == Kind.DOUBLE || face == solidFace() ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED; }

    @Override public boolean doesSideBlockRendering(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        if (kind == Kind.DOUBLE || !opaque || ForgeModContainer.disableStairSlabCulling) { return super.doesSideBlockRendering(state, world, pos, face); }
        return face == solidFace();
    }

    @SuppressWarnings("deprecation") @Override @Nonnull public IBlockState getStateForPlacement(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull EnumFacing facing, float hitX, float hitY, float hitZ, int meta, @Nonnull EntityLivingBase placer) {
        if (kind == Kind.DOUBLE) { return getStateFromMeta(meta); }
        boolean upper = facing == EnumFacing.DOWN || facing != EnumFacing.UP && hitY > 0.5F;
        return (upper ? family.top : family.bottom).getStateFromMeta(meta);
    }

    @SuppressWarnings("deprecation") @Override protected boolean canSilkHarvest() { return false; }

    @Override public int quantityDropped(@Nonnull Random random) { return kind == Kind.DOUBLE ? 2 : 1; }

    @Override @Nonnull public Item getItemDropped(@Nonnull IBlockState state, @Nonnull Random rand, int fortune) { return Item.getItemFromBlock(family.bottom); }

    @SuppressWarnings("deprecation") @Override @Nonnull public ItemStack getItem(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState state) { return new ItemStack(family.bottom, 1, getMetaFromState(state)); }

    @Override public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        if (kind == Kind.BOTTOM) { super.getSubBlocks(tab, list); }
    }

    public enum Kind { BOTTOM, TOP, DOUBLE }
}
