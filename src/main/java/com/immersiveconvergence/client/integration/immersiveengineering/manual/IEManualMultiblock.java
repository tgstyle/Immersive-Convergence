package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.api.manual.ICManualMultiblock;

import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks.MultiblockManualData;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class IEManualMultiblock implements MultiblockHandler.IMultiblock {
    private final ResourceLocation id;
    private final ICManualMultiblock multiblock;

    public IEManualMultiblock(String id, ICManualMultiblock multiblock) {
        this.id = ResourceLocation.parse(id);
        this.multiblock = multiblock;
    }

    @Override public ResourceLocation getUniqueName() { return id; }

    @Override public boolean isBlockTrigger(BlockState state, Direction side, @Nonnull Level world) { return false; }

    @Override public boolean createStructure(Level world, BlockPos pos, Direction side, Player player) { return false; }

    @Override public List<StructureBlockInfo> getStructure(@Nonnull Level world) {
        List<StructureBlockInfo> structure = new ArrayList<>();
        for (int y = 0; y < multiblock.sizeY(); y++) {
            for (int z = 0; z < multiblock.sizeZ(); z++) {
                for (int x = 0; x < multiblock.sizeX(); x++) {
                    if (multiblock.stackAt(x, y, z).getItem() instanceof BlockItem item) { structure.add(new StructureBlockInfo(new BlockPos(x, y, z), item.getBlock().defaultBlockState(), null)); }
                }
            }
        }
        return structure;
    }

    @Override public float getManualScale() { return multiblock.scale(); }

    @Override public Vec3i getSize(@Nonnull Level world) { return new Vec3i(multiblock.sizeX(), multiblock.sizeY(), multiblock.sizeZ()); }

    @Override public void disassemble(Level world, BlockPos startPos, boolean mirrored, Direction clickDirectionAtCreation) {}

    @Override public BlockPos getTriggerOffset() { return BlockPos.ZERO; }

    @Override public void initializeClient(Consumer<MultiblockManualData> consumer) { consumer.accept(new Data(materials())); }

    @Override public Component getDisplayName() { return Component.literal(id.toString()); }

    private NonNullList<ItemStack> materials() {
        NonNullList<ItemStack> result = NonNullList.create();
        for (ICManualMaterial material : multiblock.materials()) {
            ItemStack stack = material.stack().isEmpty() && !material.alternatives().isEmpty() ? material.alternatives().getFirst() : material.stack();
            result.add(stack.copyWithCount(material.count()));
        }
        return result;
    }

    private record Data(NonNullList<ItemStack> materials) implements MultiblockManualData {
        @Override public NonNullList<ItemStack> getTotalMaterials() { return materials; }

        @Override public boolean canRenderFormedStructure() { return false; }

        @Override public void renderFormedStructure(PoseStack transform, MultiBufferSource buffer) {}
    }
}
