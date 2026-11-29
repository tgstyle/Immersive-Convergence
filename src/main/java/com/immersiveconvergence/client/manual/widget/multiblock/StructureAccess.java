package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.core.manual.multiblock.ViewState;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

public final class StructureAccess implements BlockAndTintGetter {
    private static final int FULL_LIGHT = 15;

    private final ICManualMultiblock multiblock;
    private final int width;
    private final int height;
    private final int length;
    private final BlockState[] states;
    private final boolean[] converted;
    @Nullable private ViewState view;
    @Nullable private ICManualMaterial highlighted;

    public StructureAccess(ICManualMultiblock multiblock) {
        this.multiblock = multiblock;
        this.width = multiblock.sizeX();
        this.height = multiblock.sizeY();
        this.length = multiblock.sizeZ();
        this.states = new BlockState[width * height * length];
        this.converted = new boolean[states.length];
    }

    public int index(int x, int y, int z) { return (y * length + z) * width + x; }

    public boolean contains(int x, int y, int z) { return x >= 0 && x < width && y >= 0 && y < height && z >= 0 && z < length; }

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

    private static boolean same(ItemStack expected, ItemStack actual) { return !expected.isEmpty() && !actual.isEmpty() && expected.getItem() == actual.getItem(); }

    @Nonnull @Override public BlockState getBlockState(@Nonnull BlockPos pos) {
        if (hidden(pos.getX(), pos.getY(), pos.getZ())) { return Blocks.AIR.defaultBlockState(); }
        return structureState(pos);
    }

    @Nonnull public BlockState structureState(@Nonnull BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (!contains(x, y, z)) { return Blocks.AIR.defaultBlockState(); }
        int index = index(x, y, z);
        if (!converted[index]) {
            states[index] = convert(multiblock.stackAt(x, y, z));
            converted[index] = true;
        }
        return states[index];
    }

    @Nonnull @Override public FluidState getFluidState(@Nonnull BlockPos pos) { return getBlockState(pos).getFluidState(); }

    @Nullable @Override public BlockEntity getBlockEntity(@Nonnull BlockPos pos) { return null; }

    @Override public int getHeight() { return height; }

    @Override public int getMinBuildHeight() { return 0; }

    @Override public float getShade(@Nonnull Direction direction, boolean shade) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 1.0F : mc.level.getShade(direction, shade);
    }

    @Nonnull @Override public LevelLightEngine getLightEngine() { return Objects.requireNonNull(Minecraft.getInstance().level).getLightEngine(); }

    @Override public int getBrightness(@Nonnull LightLayer type, @Nonnull BlockPos pos) { return FULL_LIGHT; }

    @Override public int getRawBrightness(@Nonnull BlockPos pos, int amount) { return FULL_LIGHT; }

    @Override public int getBlockTint(@Nonnull BlockPos pos, @Nonnull ColorResolver resolver) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { return 0xFFFFFF; }
        Biome plains = mc.level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
        return resolver.getColor(plains, pos.getX(), pos.getZ());
    }

    private static BlockState convert(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) { return Blocks.AIR.defaultBlockState(); }
        return blockItem.getBlock().defaultBlockState();
    }
}
