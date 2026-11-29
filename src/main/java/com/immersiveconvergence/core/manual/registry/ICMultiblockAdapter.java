package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.multiblock.MultiblockHandler.IMultiblock;
import com.immersiveconvergence.api.multiblock.TemplateMultiblock;
import com.immersiveconvergence.api.multiblock.client.ClientMultiblocks;
import com.immersiveconvergence.api.multiblock.util.MultiblockItemUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ICMultiblockAdapter {
    private ICMultiblockAdapter() {
    }

    public static ICManualMultiblock adapt(IMultiblock multiblock) { return new Adapted(multiblock); }

    public static final class Adapted implements ICManualMultiblock {
        private final IMultiblock wrapped;
        private Map<BlockPos, ItemStack> stacks;

        Adapted(IMultiblock wrapped) { this.wrapped = wrapped; }

        @Nullable private Level level() {
            Player player = ImmersiveConvergence.proxy.getClientPlayer();
            return player == null ? null : player.level();
        }

        private Map<BlockPos, ItemStack> stacks() {
            Level level = level();
            if (level == null) { return Map.of(); }
            if (stacks == null) {
                Map<BlockPos, ItemStack> built = new HashMap<>();
                for (StructureBlockInfo info : wrapped.getStructure(level)) { built.put(info.pos(), MultiblockItemUtils.getPickBlock(info.state())); }
                stacks = built;
            }
            return stacks;
        }

        public IMultiblock wrapped() { return wrapped; }

        @Override public String id() { return wrapped.getUniqueName().toString(); }

        @Override public int sizeX() { return size().getX(); }

        @Override public int sizeY() { return size().getY(); }

        @Override public int sizeZ() { return size().getZ(); }

        @Override public ItemStack stackAt(int x, int y, int z) { return stacks().getOrDefault(new BlockPos(x, y, z), ItemStack.EMPTY); }

        @Override public List<ICManualMaterial> materials() {
            List<ICManualMaterial> materials = new ArrayList<>();
            for (ItemStack stack : ClientMultiblocks.get(wrapped).getTotalMaterials()) { materials.add(new ICManualMaterial(stack.copyWithCount(1), null, stack.getCount())); }
            return materials;
        }

        @Override public float scale() { return wrapped.getManualScale(); }

        @Nullable @Override public BlockPos triggerPos() { return wrapped instanceof TemplateMultiblock template ? template.getTriggerOffset() : null; }

        private Vec3i size() {
            Level level = level();
            return level == null ? Vec3i.ZERO : wrapped.getSize(level);
        }
    }
}
