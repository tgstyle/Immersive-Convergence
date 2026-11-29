package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class StructureAccess implements IBlockAccess {
    private static final int FULL_BRIGHT = 15 << 20 | 15 << 4;

    private final ICManualMultiblock multiblock;
    private final ICMultiblock wrapped;
    private final int width;
    private final int height;
    private final int length;
    private final IBlockState[] states;
    private final boolean[] converted;
    @Nullable private ViewState view;
    @Nullable private ICManualMaterial highlighted;

    public StructureAccess(ICManualMultiblock multiblock) {
        this.multiblock = multiblock;
        this.wrapped = multiblock instanceof ICMultiblockAdapter.Adapted ? ((ICMultiblockAdapter.Adapted)multiblock).wrapped() : null;
        this.width = multiblock.sizeX();
        this.height = multiblock.sizeY();
        this.length = multiblock.sizeZ();
        this.states = new IBlockState[width * height * length];
        this.converted = new boolean[states.length];
    }

    public int index(int x, int y, int z) { return (y * length + z) * width + x; }

    public boolean contains(int x, int y, int z) { return x >= 0 && x < width && y >= 0 && y < height && z >= 0 && z < length; }

    @Nullable @Override public TileEntity getTileEntity(@Nonnull BlockPos pos) { return null; }

    @Override public int getCombinedLight(@Nonnull BlockPos pos, int lightValue) { return FULL_BRIGHT; }

    public void view(@Nullable ViewState view, @Nullable ICManualMaterial highlighted) {
        this.view = view;
        this.highlighted = highlighted;
    }

    public boolean hidden(int x, int y, int z) {
        if (view != null && view.layerHidden(y)) { return true; }
        return highlighted != null && !matches(highlighted, multiblock.stackAt(x, y, z));
    }

    private static boolean matches(ICManualMaterial material, ItemStack stack) {
        if (same(material.stack(), stack)) { return true; }
        for (ItemStack alternative : material.alternatives()) {
            if (same(alternative, stack)) { return true; }
        }
        return false;
    }

    private static boolean same(ItemStack expected, ItemStack actual) {
        if (expected.isEmpty() || actual.isEmpty() || expected.getItem() != actual.getItem()) { return false; }
        int damage = expected.getItemDamage();
        return damage == OreDictionary.WILDCARD_VALUE || damage == actual.getItemDamage();
    }

    @Nonnull @Override public IBlockState getBlockState(@Nonnull BlockPos pos) {
        if (hidden(pos.getX(), pos.getY(), pos.getZ())) { return Blocks.AIR.getDefaultState(); }
        return structureState(pos);
    }

    @Nonnull public IBlockState structureState(@Nonnull BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (!contains(x, y, z)) { return Blocks.AIR.getDefaultState(); }
        int index = index(x, y, z);
        if (!converted[index]) {
            states[index] = convert(index, multiblock.stackAt(x, y, z));
            converted[index] = true;
        }
        return states[index];
    }

    @Override public boolean isAirBlock(@Nonnull BlockPos pos) { return getBlockState(pos).getBlock() == Blocks.AIR; }

    @Nonnull @Override public Biome getBiome(@Nonnull BlockPos pos) { return Biomes.PLAINS; }

    @Override public int getStrongPower(@Nonnull BlockPos pos, @Nonnull EnumFacing direction) { return 0; }

    @Nonnull @Override public WorldType getWorldType() { return WorldType.DEFAULT; }

    @Override public boolean isSideSolid(@Nonnull BlockPos pos, @Nonnull EnumFacing side, boolean defaultValue) { return false; }

    @SuppressWarnings("deprecation")
    private IBlockState convert(int index, ItemStack stack) {
        if (stack == null || stack.isEmpty()) { return Blocks.AIR.getDefaultState(); }
        IBlockState state;
        if (wrapped != null) {
            state = wrapped.getBlockstateFromStack(index, stack);
        } else if (stack.getItem() instanceof ItemBlock) {
            state = ((ItemBlock)stack.getItem()).getBlock().getStateFromMeta(stack.getItemDamage());
        } else {
            state = null;
        }
        return state == null ? Blocks.AIR.getDefaultState() : state;
    }
}
