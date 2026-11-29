package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.multiblock.ICMaterial;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.api.multiblock.TemplateMultiblock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public final class ICMultiblockAdapter {
    private ICMultiblockAdapter() {
    }

    public static ICManualMultiblock adapt(ICMultiblock multiblock) { return new Adapted(multiblock); }

    public static final class Adapted implements ICManualMultiblock {
        private final ICMultiblock wrapped;
        private ItemStack[][][] manual;

        Adapted(ICMultiblock wrapped) { this.wrapped = wrapped; }

        private ItemStack[][][] manual() {
            if (manual == null) {
                ItemStack[][][] structure = wrapped.getStructureManual();
                manual = structure == null ? new ItemStack[0][][] : structure;
            }
            return manual;
        }

        public ICMultiblock wrapped() { return wrapped; }

        @Override public String id() { return wrapped.getUniqueName(); }

        @Override public int sizeX() {
            ItemStack[][][] structure = manual();
            return structure.length == 0 || structure[0].length == 0 ? 0 : structure[0][0].length;
        }

        @Override public int sizeY() { return manual().length; }

        @Override public int sizeZ() {
            ItemStack[][][] structure = manual();
            return structure.length == 0 ? 0 : structure[0].length;
        }

        @Override public ItemStack stackAt(int x, int y, int z) {
            ItemStack[][][] structure = manual();
            if (y < 0 || y >= structure.length) { return ItemStack.EMPTY; }
            ItemStack[][] layer = structure[y];
            if (z < 0 || z >= layer.length) { return ItemStack.EMPTY; }
            ItemStack[] row = layer[z];
            if (x < 0 || x >= row.length || row[x] == null) { return ItemStack.EMPTY; }
            return row[x];
        }

        @Override public List<ICManualMaterial> materials() {
            List<ICMaterial> source = wrapped.getTotalMaterialList();
            List<ICManualMaterial> materials = new ArrayList<>();
            for (ICMaterial material : source) { materials.add(adaptMaterial(material)); }
            return materials;
        }

        @Override public float scale() { return wrapped.getManualScale(); }

        @Override public BlockPos triggerPos() { return wrapped instanceof TemplateMultiblock ? ((TemplateMultiblock)wrapped).primaryTrigger() : null; }

        private static ICManualMaterial adaptMaterial(ICMaterial material) {
            String oreName = material.oreName();
            if (oreName == null) { return new ICManualMaterial(material.stack(), null, material.count()); }
            List<ItemStack> ores = OreDictionary.getOres(oreName);
            ItemStack first = ores.isEmpty() ? ItemStack.EMPTY : ores.get(0);
            return new ICManualMaterial(first, ores, material.count());
        }
    }
}
