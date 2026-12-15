package com.immersiveconvergence.api.block;

import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeModContainer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Supplier;

public class ICBlockSlab<E extends Enum<E> & ICBlockBase.IBlockEnum> extends ICBlockTileProvider<E> {
    public static final PropertyInteger SLAB_TYPE = PropertyInteger.create("slabtype", 0, 2);
    private static final AxisAlignedBB BOTTOM_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.5D, 1.0D);
    private static final AxisAlignedBB TOP_BOX = new AxisAlignedBB(0.0D, 0.5D, 0.0D, 1.0D, 1.0D, 1.0D);
    private final Supplier<? extends ICTileEntitySlab> tileFactory;
    private final boolean opaque;

    public ICBlockSlab(ICBlockBase<?> full, Class<E> types, String name, Supplier<? extends ICTileEntitySlab> tileFactory) {
        super(full.context, name, full.getDefaultState().getMaterial(), PropertyEnum.create("type", types), ICItemSlab.class, SLAB_TYPE);
        this.tileFactory = tileFactory;
        this.opaque = full.getDefaultState().isOpaqueCube();
        setAllNotNormalBlock();
        if (!opaque) { this.lightOpacity = 0; }
        this.useNeighborBrightness = true;
    }

    private static int slabType(IBlockAccess world, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        return tile instanceof ICTileEntitySlab ? ((ICTileEntitySlab)tile).getSlabType() : ICTileEntitySlab.BOTTOM;
    }

    private static EnumFacing solidFace(int type) { return type == ICTileEntitySlab.TOP ? EnumFacing.UP : EnumFacing.DOWN; }

    @Override @Nullable public TileEntity createBasicTE(World world, E type) { return tileFactory.get(); }

    @Override @Nonnull public IBlockState getActualState(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) { return super.getActualState(state, world, pos).withProperty(SLAB_TYPE, slabType(world, pos)); }

    @Override @Nonnull public AxisAlignedBB getBoundingBox(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
        int type = slabType(world, pos);
        return type == ICTileEntitySlab.DOUBLE ? FULL_BLOCK_AABB : type == ICTileEntitySlab.TOP ? TOP_BOX : BOTTOM_BOX;
    }

    @SuppressWarnings("deprecation") @Override public boolean isSideSolid(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        int type = slabType(world, pos);
        return type == ICTileEntitySlab.DOUBLE || side == solidFace(type);
    }

    @SuppressWarnings("deprecation") @Override @Nonnull public BlockFaceShape getBlockFaceShape(@Nonnull IBlockAccess world, @Nonnull IBlockState state, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        int type = slabType(world, pos);
        return type == ICTileEntitySlab.DOUBLE || face == solidFace(type) ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override public boolean doesSideBlockRendering(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        int type = slabType(world, pos);
        if (type == ICTileEntitySlab.DOUBLE) { return opaque; }
        return opaque && !ForgeModContainer.disableStairSlabCulling && face == solidFace(type);
    }

    @Override public void onITBlockPlacedBy(World world, BlockPos pos, IBlockState state, EnumFacing side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack) {
        super.onITBlockPlacedBy(world, pos, state, side, hitX, hitY, hitZ, placer, stack);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof ICTileEntitySlab) { ((ICTileEntitySlab)tile).setSlabType(side == EnumFacing.DOWN || side != EnumFacing.UP && hitY >= 0.5F ? ICTileEntitySlab.TOP : ICTileEntitySlab.BOTTOM); }
    }

    @Override public void getDrops(@Nonnull NonNullList<ItemStack> drops, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull IBlockState state, int fortune) { drops.add(new ItemStack(this, slabType(world, pos) == ICTileEntitySlab.DOUBLE ? 2 : 1, getMetaFromState(state))); }

    @Override public void harvestBlock(@Nonnull World world, @Nonnull EntityPlayer player, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nullable TileEntity tile, @Nonnull ItemStack stack) {
        if (tile instanceof ICTileEntitySlab && ((ICTileEntitySlab)tile).getSlabType() == ICTileEntitySlab.DOUBLE) {
            StatBase stat = StatList.getBlockStats(this);
            if (stat != null) { player.addStat(stat); }
            player.addExhaustion(0.005F);
            spawnAsEntity(world, pos, new ItemStack(this, 2, getMetaFromState(state)));
            return;
        }
        super.harvestBlock(world, player, pos, state, tile, stack);
    }

    @SuppressWarnings("deprecation") @Override protected boolean canSilkHarvest() { return false; }
}
