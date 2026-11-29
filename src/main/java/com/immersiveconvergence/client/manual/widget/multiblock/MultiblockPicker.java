package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.core.manual.multiblock.ViewState;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class MultiblockPicker {
    private static final float PICK_RADIUS = 6.0F;

    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final Vector4f projected = new Vector4f();

    public ItemStack pick(StructureAccess access, ViewState state, ICManualMultiblock mb, Matrix4f model, int mouseX, int mouseY) {
        float radiusSquared = PICK_RADIUS * PICK_RADIUS;
        ItemStack best = ItemStack.EMPTY;
        float bestDepth = -Float.MAX_VALUE;
        for (int y = 0; y < mb.sizeY(); y++) {
            if (state.layerHidden(y)) { continue; }
            for (int z = 0; z < mb.sizeZ(); z++) {
                for (int x = 0; x < mb.sizeX(); x++) {
                    pos.set(x, y, z);
                    if (access.structureState(pos).isAir()) { continue; }
                    projected.set(x + 0.5F, y + 0.5F, z + 0.5F, 1.0F).mul(model);
                    float dx = projected.x() - mouseX;
                    float dy = projected.y() - mouseY;
                    float depth = projected.z();
                    if (dx * dx + dy * dy <= radiusSquared && depth > bestDepth) {
                        bestDepth = depth;
                        best = mb.stackAt(x, y, z);
                    }
                }
            }
        }
        return best;
    }
}
