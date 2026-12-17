package com.immersiveconvergence.core.integration.immersiveengineering;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.energy.wires.ImmersiveNetHandler;
import blusunrize.immersiveengineering.api.energy.wires.TileEntityImmersiveConnectable;
import blusunrize.immersiveengineering.api.shader.CapabilityShader;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler.DefaultFurnaceAdapter;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler.HeatableAdapter;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler.IExternalHeatable;
import blusunrize.immersiveengineering.client.models.IOBJModelCallback;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.util.inventory.IEInventoryHandler;
import blusunrize.immersiveengineering.common.util.inventory.IIEInventory;
import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.client.IICOBJModelCallback;
import com.immersiveconvergence.api.util.ICFurnaceHeater;
import com.immersiveconvergence.api.wires.fittings.ICTileEntityConnectable;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.items.IItemHandler;

import java.util.Set;
import javax.annotation.Nullable;

public final class IETileBridge {
    private IETileBridge() {}

    public static void removeStateFromSmartModelCache(IExtendedBlockState state) { ImmersiveEngineering.proxy.removeStateFromSmartModelCache(state); }

    public static double renderDistanceMultiplier() { return Config.IEConfig.increasedTileRenderdistance; }

    @Nullable public static NonNullList<ItemStack> droppedItems(TileEntity tile) { return tile instanceof IIEInventory ? ((IIEInventory)tile).getDroppedItems() : null; }

    public static boolean isInventoryHandler(IItemHandler handler) { return handler instanceof IEInventoryHandler; }

    public static void clearConnections(TileEntity tile, World world, boolean dropWires) {
        if (tile instanceof IImmersiveConnectable) { ImmersiveNetHandler.INSTANCE.clearAllConnectionsFor(tile.getPos(), world, dropWires); }
    }

    public static void onEntityCollision(TileEntity tile, World world, Entity entity) {
        if (tile instanceof TileEntityIEBase) { ((TileEntityIEBase)tile).onEntityCollision(world, entity); }
    }

    @SuppressWarnings("unchecked") private static <T> IEOBJCallbackAdapter<T> adapt(IICOBJModelCallback<T> callback) { return (IEOBJCallbackAdapter<T>)ImmersiveConvergence.proxy.objCallbackAdapter(callback); }

    public static net.minecraftforge.common.property.IUnlistedProperty<?> objCallbackProperty() { return IOBJModelCallback.PROPERTY; }

    public static net.minecraftforge.common.property.IUnlistedProperty<?> connectionsProperty() { return blusunrize.immersiveengineering.api.IEProperties.CONNECTIONS; }

    public static IExtendedBlockState extendState(IExtendedBlockState extended, TileEntity tile) {
        if (extended.getUnlistedNames().contains(IOBJModelCallback.PROPERTY)) {
            if (tile instanceof IOBJModelCallback) { extended = extended.withProperty(IOBJModelCallback.PROPERTY, (IOBJModelCallback<?>)tile); }
            else if (tile instanceof IICOBJModelCallback) { extended = extended.withProperty(IOBJModelCallback.PROPERTY, adapt((IICOBJModelCallback<?>)tile)); }
        }
        if (extended.getUnlistedNames().contains(blusunrize.immersiveengineering.api.IEProperties.CONNECTIONS)) {
            Set<?> conns = wireConnections(tile);
            if (conns != null) { extended = extended.withProperty(blusunrize.immersiveengineering.api.IEProperties.CONNECTIONS, conns); }
        }
        if (extended.getUnlistedNames().contains(CapabilityShader.BLOCKSTATE_PROPERTY) && tile.hasCapability(CapabilityShader.SHADER_CAPABILITY, null)) { extended = extended.withProperty(CapabilityShader.BLOCKSTATE_PROPERTY, tile.getCapability(CapabilityShader.SHADER_CAPABILITY, null)); }
        return extended;
    }

    @Nullable public static Set<?> wireConnections(TileEntity tile) {
        if (tile instanceof TileEntityImmersiveConnectable) { return ((TileEntityImmersiveConnectable)tile).genConnBlockstate(); }
        if (tile instanceof ICTileEntityConnectable) { return ((ICTileEntityConnectable)tile).wireConnections(); }
        return null;
    }

    @SuppressWarnings("unchecked") public static int heatExternal(TileEntity target, int energyAvailable, boolean redstone) {
        if (target instanceof IExternalHeatable) { return ((IExternalHeatable)target).doHeatTick(energyAvailable, redstone); }
        HeatableAdapter<TileEntity> adapter = ExternalHeaterHandler.getHeatableAdapter(target.getClass());
        if (adapter == null) { return 0; }
        if (adapter.getClass() == DefaultFurnaceAdapter.class && target instanceof TileEntityFurnace) { return ICFurnaceHeater.heat((TileEntityFurnace)target, energyAvailable, redstone, Math.max(1, ExternalHeaterHandler.defaultFurnaceEnergyCost), ExternalHeaterHandler.defaultFurnaceSpeedupCost); }
        return adapter.doHeatTick(target, energyAvailable, redstone);
    }
}
