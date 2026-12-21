package com.immersiveconvergence.core.proxy;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.ICSoundHandler;
import com.immersiveconvergence.api.client.IICOBJModelCallback;
import com.immersiveconvergence.api.client.split.MultiblockTextureHandler;
import com.immersiveconvergence.api.client.split.SplitModelHandler;
import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.api.manual.ICManualEvents;
import com.immersiveconvergence.api.network.BinaryTileSyncMessage;
import com.immersiveconvergence.api.network.MessageStopSound;
import com.immersiveconvergence.api.network.TileSyncMessage;
import com.immersiveconvergence.api.particles.ICParticleKind;
import com.immersiveconvergence.api.wires.ICWires;
import com.immersiveconvergence.client.ICModelSupport;
import com.immersiveconvergence.client.IEModelSupport;
import com.immersiveconvergence.client.event.ICClientEventHandler;
import com.immersiveconvergence.client.gui.GuiRotorCreative;
import com.immersiveconvergence.client.integration.immersiveengineering.IEManualCompiler;
import com.immersiveconvergence.client.manual.ManualClientLoader;
import com.immersiveconvergence.client.manual.ManualCommand;
import com.immersiveconvergence.client.models.ICConnectionLoader;
import com.immersiveconvergence.client.models.ModelConfigurableSides;
import com.immersiveconvergence.client.renderer.IEParticleTextures;
import com.immersiveconvergence.client.renderer.TileRenderBarrelOpen;
import com.immersiveconvergence.client.renderer.TileRenderRotorCreative;
import com.immersiveconvergence.client.renderer.ip.IPPumpjackSupport;
import com.immersiveconvergence.client.util.ICClientBridge;
import com.immersiveconvergence.client.util.ICClientEffects;
import com.immersiveconvergence.client.util.ICWireClientView;
import com.immersiveconvergence.client.util.IEClientOBJCallbackAdapter;
import com.immersiveconvergence.client.util.IEWireClientView;
import com.immersiveconvergence.common.ICContent;
import com.immersiveconvergence.common.blocks.types.ICBlockType_MetalBarrel;
import com.immersiveconvergence.common.tileentities.TileEntityBarrelOpen;
import com.immersiveconvergence.common.tileentities.TileEntityRotorCreative;
import com.immersiveconvergence.core.integration.immersiveengineering.IEMultiblockRegistry;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import net.minecraftforge.fml.relauncher.Side;

import java.util.Objects;
import java.util.Random;

@SuppressWarnings("unused") @Mod.EventBusSubscriber(modid = ImmersiveConvergence.MODID, value = Side.CLIENT) public class ClientProxy extends CommonProxy {

    @Override public void preInit() {
        super.preInit();
        ICBridges.installClient(new ICClientBridge());
        OBJLoader.INSTANCE.addDomain(ImmersiveConvergence.MODID);
        ICWires.installClient(ICMods.immersiveEngineering() ? new IEWireClientView() : new ICWireClientView());
        if (ICMods.immersiveEngineering()) { IEModelSupport.addObjDomain(); }
        else { ModelLoaderRegistry.registerLoader(ICConnectionLoader.INSTANCE); }
        MultiblockTextureHandler.register(ImmersiveConvergence.MODID);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRotorCreative.class, new TileRenderRotorCreative());
        if (ICBlockType_MetalBarrel.BARREL_OPEN.enabled()) { ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBarrelOpen.class, new TileRenderBarrelOpen()); }
        ICIntegration.addRenderCacheClearer(ModelConfigurableSides.modelCache::clear);
        ModelLoaderRegistry.registerLoader(new ModelConfigurableSides.Loader());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ICClientEventHandler());
        if (ICMods.immersiveEngineering()) { registerSplitModels(); }
        IEParticleTextures.register();
        if (ICMods.immersivePetroleum()) { IPPumpjackSupport.init(); }
    }

    @Override public void loadComplete() {
        if (ICMods.immersivePetroleum()) { IPPumpjackSupport.bindRenderer(); }
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(manager -> ManualRegistry.get().reload());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) public static void registerPetroleumModels(ModelRegistryEvent event) { if (ICMods.immersivePetroleum()) { IPPumpjackSupport.registerStateMapper(); } }

    private static void registerSplitModels() {
        String ie = IEMultiblockRegistry.MODID;
        String[][] ownFiles = {{"arc_furnace", "IE:ArcFurnace"}, {"auto_workbench", "IE:AutoWorkbench"}, {"bottling_machine", "IE:BottlingMachine"}, {"crusher", "IE:Crusher"}, {"diesel_generator", "IE:DieselGenerator"}, {"excavator", "IE:Excavator"}, {"fermenter", "IE:Fermenter"}, {"metal_press", "IE:MetalPress"}, {"mixer", "IE:Mixer"}, {"refinery", "IE:Refinery"}, {"squeezer", "IE:Squeezer"}};
        for (String[] machine : ownFiles) {
            String file = "metal_multiblock_" + machine[0];
            SplitModelHandler.register(ie, file, null, file, null, false, false, () -> IEMultiblockRegistry.get(machine[1]));
        }
        String[][] sharedFile = {{"tank", "IE:SheetmetalTank"}, {"silo", "IE:Silo"}, {"assembler", "IE:Assembler"}, {"lightningrod", "IE:Lightningrod"}};
        for (String[] machine : sharedFile) { SplitModelHandler.register(ie, "metal_multiblock", machine[0], "metal_multiblock", machine[0], false, false, () -> IEMultiblockRegistry.get(machine[1])); }
        if (ICMods.immersivePetroleum()) { SplitModelHandler.register("immersivepetroleum", "metal_multiblock_distillationtowerparent", null, "metal_multiblock", "distillation_tower", true, false, () -> IEMultiblockRegistry.get("IP:DistillationTower")); }
    }

    private static int bookColor() {
        ICBook book = ManualRegistry.get().book(ImmersiveConvergence.MODID);
        return book == null ? 0xFFFFFF : book.color();
    }

    @SubscribeEvent public static void registerModels(ModelRegistryEvent event) {
        for (Block block : ICContent.registeredICBlocks) {
            ResourceLocation loc = Block.REGISTRY.getNameForObject(block);
            Item blockItem = Item.getItemFromBlock(block);
            if (ICModelSupport.isMetaBlock(block)) { ICModelSupport.registerMetaBlock(block, loc, blockItem); }
            else { ModelLoader.setCustomModelResourceLocation(blockItem, 0, new ModelResourceLocation(loc, "inventory")); }
        }
        if (ICContent.itemFormationTool != null) { ModelLoader.setCustomModelResourceLocation(ICContent.itemFormationTool, 0, new ModelResourceLocation(Objects.requireNonNull(ICContent.itemFormationTool.getRegistryName()), "inventory")); }
        if (ICContent.itemManual != null) { ModelLoader.setCustomModelResourceLocation(ICContent.itemManual, 0, new ModelResourceLocation(Objects.requireNonNull(ICContent.itemManual.getRegistryName()), "inventory")); }
    }

    @Override public void init() {
        ImmersiveConvergence.packetHandler.registerMessage(TileSyncMessage.HandlerClient.class, TileSyncMessage.class, 0, Side.CLIENT);
        ImmersiveConvergence.packetHandler.registerMessage(TileSyncMessage.HandlerServer.class, TileSyncMessage.class, 0, Side.SERVER);
        ImmersiveConvergence.packetHandler.registerMessage(MessageStopSound.HandlerClient.class, MessageStopSound.class, 1, Side.CLIENT);
        ImmersiveConvergence.packetHandler.registerMessage(BinaryTileSyncMessage.HandlerClient.class, BinaryTileSyncMessage.class, 3, Side.CLIENT);
        ImmersiveConvergence.packetHandler.registerMessage(BinaryTileSyncMessage.HandlerServer.class, BinaryTileSyncMessage.class, 3, Side.SERVER);
        ICManual.registerBook(ICBook.builder(ImmersiveConvergence.MODID).title("manual.immersiveconvergence.title").landing("manual.immersiveconvergence.landing").color(0x8B4513).build());
        if (ICContent.itemManual != null) { Minecraft.getMinecraft().getItemColors().registerItemColorHandler((stack, tintIndex) -> tintIndex == 1 ? bookColor() : 0xFFFFFF, ICContent.itemManual); }
        ManualClientLoader.install();
        if (IEManualCompiler.enabled()) { ICManualEvents.onReload(IEManualCompiler::compileAll); }
        if (ICManual.ownBook()) { ManualCommand.install(); }
        ManualRegistry.get().reload();
    }

    @Override public void postInit() {
        super.postInit();
        ICManual.addEntry("multiblockDisassembly", ICManual.CAT_CONSTRUCTION, ICManual.text("multiblockDisassembly0"));
        ICManual.addEntry("clearingTanks", ICManual.CAT_CONSTRUCTION, ICManual.text("clearingTanks0"));
        if (ICContent.itemFormationTool != null) { ICManual.addEntry("formationTool", ICManual.CAT_TOOLS, ICManual.crafting("formationTool0", new ItemStack(ICContent.itemFormationTool))); }
        if (ICBlockType_MetalBarrel.BARREL.enabled()) { ICManual.addEntry("barrelCreative", ICManual.CAT_GENERAL, ICManual.text("barrelCreative0"), ICManual.text("barrelCreative1")); }
        if (ICBlockType_MetalBarrel.BARREL_OPEN.enabled()) { ICManual.addEntry("openBarrel", ICManual.CAT_GENERAL, ICManual.crafting("openBarrel0", new ItemStack(ICContent.blockMetalBarrel, 1, ICBlockType_MetalBarrel.BARREL_OPEN.getMeta())), ICManual.text("openBarrel1")); }
        if (ICBlockType_MetalBarrel.BARREL_STEEL.enabled()) { ICManual.addEntry("steelBarrel", ICManual.CAT_GENERAL, ICManual.crafting("steelBarrel0", new ItemStack(ICContent.blockMetalBarrel, 2, ICBlockType_MetalBarrel.BARREL_STEEL.getMeta()))); }
        if (ICBlockType_MetalBarrel.BARREL_METAL.enabled()) { ICManual.addEntry("metalBarrel", ICManual.CAT_GENERAL, ICManual.crafting("metalBarrel0", new ItemStack(ICContent.blockMetalBarrel, 1, ICBlockType_MetalBarrel.BARREL_METAL.getMeta()))); }
    }

    @Override public boolean isMultiplayerClient() { return !Minecraft.getMinecraft().isSingleplayer(); }

    @Override public void scheduleClient(Runnable task) { Minecraft.getMinecraft().addScheduledTask(task); }

    @Override public World clientWorld() { return Minecraft.getMinecraft().world; }

    @Override public void openRotorCreativeGui(TileEntityRotorCreative tile) { Minecraft.getMinecraft().displayGuiScreen(new GuiRotorCreative(tile)); }

    @Override public <T> Object objCallbackAdapter(IICOBJModelCallback<T> callback) { return new IEClientOBJCallbackAdapter<>(callback); }

    @Override public String format(String key, Object... args) { return I18n.format(key, args); }

    @Override public TRSRTransformation modelRotation(int angleX, int angleY) { return TRSRTransformation.from(ModelRotation.getModelRotation(angleX, angleY)); }

    @Override public int fluidColor(FluidStack fluid) { return ICClientUtils.fluidColor(fluid); }

    @Override public boolean skipParticles(Random rand, BlockPos pos, double distanceLimit) {
        int particleSetting = Minecraft.getMinecraft().gameSettings.particleSetting;
        if (particleSetting == 2 || (particleSetting == 1 && rand.nextInt(3) == 0)) { return true; }
        EntityPlayer player = Minecraft.getMinecraft().player;
        return pos.distanceSq(player.posX, player.posY, player.posZ) > distanceLimit * distanceLimit;
    }

    @Override public void addParticle(ICParticleKind kind, World world, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b) { ICClientEffects.addParticle(kind, world, x, y, z, vx, vy, vz, r, g, b); }

    @SubscribeEvent public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) { ICSoundHandler.deleteAllSounds(); }

    @SubscribeEvent public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) { ICSoundHandler.deleteAllSounds(); }

    @SubscribeEvent public static void onDisconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) { ICSoundHandler.deleteAllSounds(); }
}
