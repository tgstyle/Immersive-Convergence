package com.immersiveconvergence.api.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;

import javax.annotation.Nonnull;

public class ICBlockStairs extends BlockStairs {
    public final String name;
    private final BlockRenderLayer layer;

    public ICBlockStairs(BlockContext context, String name, IBlockState modelState, BlockRenderLayer layer) {
        super(modelState);
        this.name = name;
        this.layer = layer;
        setTranslationKey(context.modid + "." + name);
        setCreativeTab(context.creativeTab);
        context.registeredBlocks.add(this);
        context.registeredItems.add(new ItemBlock(this));
    }

    @Override public boolean canRenderInLayer(@Nonnull IBlockState state, @Nonnull BlockRenderLayer renderLayer) { return renderLayer == layer; }

    @Override @Nonnull public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(HALF, (meta & 4) != 0 ? EnumHalf.TOP : EnumHalf.BOTTOM); }

    @Override public int getMetaFromState(@Nonnull IBlockState state) { return state.getValue(FACING).getHorizontalIndex() | (state.getValue(HALF) == EnumHalf.TOP ? 4 : 0); }
}
