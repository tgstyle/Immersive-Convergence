package com.immersiveconvergence.api.gui;

import com.immersiveconvergence.api.block.BlockContext;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IGuiTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import java.util.function.Supplier;

public final class ICGuiUtils {
    private ICGuiUtils() {}

    public static <T extends TileEntity & IGuiTile> void openGuiForTile(Object modInstance, EntityPlayer player, T tile) { player.openGui(modInstance, tile.getGuiID(), tile.getWorld(), tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ()); }

    public static BlockContext.GuiOpener opener(Supplier<?> modInstance) {
        return new BlockContext.GuiOpener() {
            @Override public <T extends TileEntity & IGuiTile> void open(EntityPlayer player, T tile) { openGuiForTile(modInstance.get(), player, tile); }
        };
    }
}
