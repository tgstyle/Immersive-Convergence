package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class IEManualMultiblock implements MultiblockHandler.IMultiblock {
    private final String id;
    private final ICManualMultiblock multiblock;

    public IEManualMultiblock(String id, ICManualMultiblock multiblock) {
        this.id = id;
        this.multiblock = multiblock;
    }

    @Override public String getUniqueName() { return id; }

    @Override public boolean isBlockTrigger(IBlockState state) { return false; }

    @Override public boolean createStructure(World world, BlockPos pos, EnumFacing side, EntityPlayer player) { return false; }

    @Override public ItemStack[][][] getStructureManual() {
        ItemStack[][][] structure = new ItemStack[multiblock.sizeY()][multiblock.sizeZ()][multiblock.sizeX()];
        for (int y = 0; y < structure.length; y++) {
            for (int z = 0; z < structure[y].length; z++) {
                for (int x = 0; x < structure[y][z].length; x++) { structure[y][z][x] = multiblock.stackAt(x, y, z); }
            }
        }
        return structure;
    }

    @Override public IngredientStack[] getTotalMaterials() {
        List<ICManualMaterial> materials = multiblock.materials();
        IngredientStack[] result = new IngredientStack[materials.size()];
        for (int i = 0; i < result.length; i++) { result[i] = ingredient(materials.get(i)); }
        return result;
    }

    @Override public boolean overwriteBlockRender(ItemStack stack, int iterator) { return false; }

    @Override public float getManualScale() { return multiblock.scale(); }

    @Override public boolean canRenderFormedStructure() { return false; }

    @Override public void renderFormedStructure() {
    }

    private static IngredientStack ingredient(ICManualMaterial material) {
        if (!material.alternatives().isEmpty()) { return new IngredientStack(material.alternatives(), material.count()); }
        ItemStack stack = material.stack().copy();
        stack.setCount(material.count());
        return new IngredientStack(stack);
    }
}
