package com.immersiveconvergence.client.manual.widget.multiblock;

import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.core.manual.multiblock.ViewState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.BufferUtils;
import org.lwjgl.util.glu.GLU;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public final class MultiblockPicker {
    private static final float PICK_RADIUS = 6.0F;

    private final FloatBuffer modelviewBuffer = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer projectionBuffer = BufferUtils.createFloatBuffer(16);
    private final IntBuffer viewportBuffer = BufferUtils.createIntBuffer(16);
    private final FloatBuffer projected = BufferUtils.createFloatBuffer(3);
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    public ItemStack pick(StructureAccess access, ViewState state, ICManualMultiblock mb, float[] modelview, float[] projection, int[] viewport, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getMinecraft();
        int factor = new ScaledResolution(mc).getScaleFactor();
        float windowX = mouseX * (float)factor;
        float windowY = mc.displayHeight - mouseY * (float)factor;
        float radius = PICK_RADIUS * factor;
        float radiusSquared = radius * radius;
        modelviewBuffer.clear();
        modelviewBuffer.put(modelview).flip();
        projectionBuffer.clear();
        projectionBuffer.put(projection).flip();
        viewportBuffer.clear();
        viewportBuffer.put(viewport).flip();
        ItemStack best = ItemStack.EMPTY;
        float bestDepth = Float.MAX_VALUE;
        for (int y = 0; y < mb.sizeY(); y++) {
            if (state.layerHidden(y)) { continue; }
            for (int z = 0; z < mb.sizeZ(); z++) {
                for (int x = 0; x < mb.sizeX(); x++) {
                    pos.setPos(x, y, z);
                    if (access.isAirBlock(pos)) { continue; }
                    projected.clear();
                    if (!GLU.gluProject(x + 0.5F, y + 0.5F, z + 0.5F, modelviewBuffer, projectionBuffer, viewportBuffer, projected)) { continue; }
                    float dx = projected.get(0) - windowX;
                    float dy = projected.get(1) - windowY;
                    float depth = projected.get(2);
                    if (dx * dx + dy * dy <= radiusSquared && depth < bestDepth) {
                        bestDepth = depth;
                        best = mb.stackAt(x, y, z);
                    }
                }
            }
        }
        return best;
    }
}
