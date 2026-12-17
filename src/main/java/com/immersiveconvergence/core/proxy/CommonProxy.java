package com.immersiveconvergence.core.proxy;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.client.IICOBJModelCallback;
import com.immersiveconvergence.api.network.BinaryTileSyncMessage;
import com.immersiveconvergence.api.network.MessageStopSound;
import com.immersiveconvergence.api.network.TileSyncMessage;
import com.immersiveconvergence.api.particles.ICParticleKind;
import com.immersiveconvergence.common.tileentities.TileEntityRotorCreative;
import com.immersiveconvergence.core.integration.immersiveengineering.IEIntegrationBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEOBJCallbackAdapter;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Random;
import javax.annotation.Nullable;

public class CommonProxy {

    public void preInit() { MinecraftForge.EVENT_BUS.register(this); }

    public void init() {
        ImmersiveConvergence.packetHandler.registerMessage(TileSyncMessage.HandlerServer.class, TileSyncMessage.class, 0, Side.SERVER);
        ImmersiveConvergence.packetHandler.registerMessage(MessageStopSound.HandlerClient.class, MessageStopSound.class, 1, Side.CLIENT);
        ImmersiveConvergence.packetHandler.registerMessage(BinaryTileSyncMessage.HandlerServer.class, BinaryTileSyncMessage.class, 3, Side.SERVER);
    }

    public void postInit() { }

    public void loadComplete() {}

    public boolean isMultiplayerClient() { return false; }

    public void scheduleClient(Runnable task) {}

    @Nullable public World clientWorld() { return null; }

    public void openRotorCreativeGui(TileEntityRotorCreative tile) {}

    public <T> Object objCallbackAdapter(IICOBJModelCallback<T> callback) { return new IEOBJCallbackAdapter<>(callback); }

    public String format(String key, Object... args) { return new TextComponentTranslation(key, args).getUnformattedText(); }

    public TRSRTransformation modelRotation(int angleX, int angleY) { return TRSRTransformation.identity(); }

    public int fluidColor(FluidStack fluid) { return 0xff000000 | fluid.getFluid().getColor(fluid); }

    public boolean skipParticles(Random rand, BlockPos pos, double distanceLimit) { return true; }

    public void addParticle(ICParticleKind kind, World world, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b) {}

    @SubscribeEvent public void onWorldUnload(WorldEvent.Unload event) { if (ICMods.immersiveEngineering()) { IEIntegrationBridge.forgetIndirectConnections(event.getWorld().provider.getDimension()); } }
}
