package com.immersiveconvergence.core.proxy;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.block.BlockInterfaces;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.client.ConfigurableSidesModel;
import com.immersiveconvergence.api.client.StandaloneModel;
import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.api.manual.ICManualEvents;
import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.api.multiblock.MultiblockDataLoader;
import com.immersiveconvergence.api.particles.CampfireSmokeProvider;
import com.immersiveconvergence.api.particles.ColoredSmokeProvider;
import com.immersiveconvergence.api.particles.SmokeCustomProvider;
import com.immersiveconvergence.api.wires.ICWires;
import com.immersiveconvergence.client.gui.RotorCreativeScreen;
import com.immersiveconvergence.client.integration.immersiveengineering.manual.IEManualCompiler;
import com.immersiveconvergence.client.models.ICRotorModels;
import com.immersiveconvergence.client.renderer.BarrelOpenRenderer;
import com.immersiveconvergence.client.renderer.RotorCreativeRenderer;
import com.immersiveconvergence.client.util.ICClientBridge;
import com.immersiveconvergence.client.util.ICClientEffects;
import com.immersiveconvergence.client.util.ICWireClientView;
import com.immersiveconvergence.client.util.IEWireClientView;
import com.immersiveconvergence.client.util.IfabLookPackInstaller;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.manual.registry.ManualRecipes;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.registration.ICBlockEntities;
import com.immersiveconvergence.core.registration.ICBlocks;
import com.immersiveconvergence.core.registration.ICItems;
import com.immersiveconvergence.core.registration.ICMenuTypes;
import com.immersiveconvergence.core.registration.ICParticles;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

@EventBusSubscriber(modid = ICLib.MODID, value = Dist.CLIENT) public class ClientProxy extends CommonProxy {

    @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
        ICBridges.installClient(new ICClientBridge());
        if (ICMods.immersiveEngineering()) { ICWires.installClient(new IEWireClientView()); }
        else { ICWires.installClient(new ICWireClientView()); }
        event.enqueueWork(() -> {
            ICManual.registerBook(ICBook.builder(ICLib.MODID).title("manual.immersiveconvergence.title").landing("manual.immersiveconvergence.landing").color(0x8B4513).build());
            ICManual.addEntry("multiblockDisassembly", ICManual.CAT_CONSTRUCTION, ICManual.text("multiblockDisassembly0"));
            ICManual.addEntry("clearingTanks", ICManual.CAT_CONSTRUCTION, ICManual.text("clearingTanks0"));
            if (ICItems.FORMATION_TOOL != null) { ICManual.addEntry("technologistsWrench", ICManual.CAT_TOOLS, ICManual.crafting("technologistsWrench0", new ItemStack(ICItems.FORMATION_TOOL.get()))); }
            if (ICBlocks.BARREL_CREATIVE != null) { ICManual.addEntry("barrelCreative", ICManual.CAT_GENERAL, ICManual.text("barrelCreative0"), ICManual.text("barrelCreative1")); }
            if (ICBlocks.BARREL_OPEN != null) { ICManual.addEntry("openBarrel", ICManual.CAT_GENERAL, ICManual.crafting("openBarrel0", new ItemStack(ICBlocks.BARREL_OPEN.get(), 1)), ICManual.text("openBarrel1")); }
            if (ICBlocks.BARREL_STEEL != null) { ICManual.addEntry("steelBarrel", ICManual.CAT_GENERAL, ICManual.crafting("steelBarrel0", new ItemStack(ICBlocks.BARREL_STEEL.get(), 2))); }
            if (ICBlocks.BARREL_METAL != null) { ICManual.addEntry("metalBarrel", ICManual.CAT_GENERAL, ICManual.crafting("metalBarrel0", new ItemStack(ICBlocks.BARREL_METAL.get(), 1))); }
            ICManualTokens.registerConfigGetter(ICLib.MODID, key -> "barrel_creative_outputAmount".equals(key) ? ICCommonConfig.barrelCreativeOutputAmount : null);
            if (ICMods.immersiveEngineering()) { ICManualEvents.onReload(IEManualCompiler::compileAll); }
            MultiblockDataLoader.onReload(() -> Minecraft.getInstance().execute(() -> ManualRegistry.get().reload()));
        });
    }

    @SubscribeEvent public static void onRecipesUpdated(RecipesUpdatedEvent event) { ManualRecipes.clear(); }

    @SubscribeEvent public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ICParticles.COLORED_SMOKE.get(), ColoredSmokeProvider::new);
        event.registerSpriteSet(ICParticles.SMOKE_CUSTOM.get(), SmokeCustomProvider::new);
        event.registerSpriteSet(ICParticles.CAMPFIRE_SMOKE.get(), CampfireSmokeProvider::new);
    }

    @SubscribeEvent public static void registerModelLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ICLib.rl("conf_sides"), ConfigurableSidesModel.Loader.INSTANCE);
        ICRotorModels.ROTOR_CREATIVE = new StandaloneModel(ICLib.rl("dynamic/rotor_creative"));
        ICRotorModels.ROTOR_CREATIVE_EAST_WEST = new StandaloneModel(ICLib.rl("dynamic/rotor_creative_east_west"));
    }

    @SubscribeEvent public static void registerMenuScreens(RegisterMenuScreensEvent event) { event.register(ICMenuTypes.ROTOR_CREATIVE.getType(), RotorCreativeScreen::new); }

    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ICBlockEntities.ROTOR_CREATIVE.get(), ctx -> new RotorCreativeRenderer());
        if (ICBlockEntities.BARREL_OPEN != null) { event.registerBlockEntityRenderer(ICBlockEntities.BARREL_OPEN.get(), ctx -> new BarrelOpenRenderer()); }
    }

    @SubscribeEvent public static void onAddPackFinders(AddPackFindersEvent event) { IfabLookPackInstaller.install(event); }

    @SubscribeEvent public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        if (ICItems.MANUAL != null) { event.register((stack, tintIndex) -> tintIndex == 1 ? 0xFF000000 | bookColor() : -1, ICItems.MANUAL.get()); }
    }

    private static int bookColor() {
        ICBook book = ManualRegistry.get().book(ICLib.MODID);
        return book == null ? 0xFFFFFF : book.color();
    }

    @SubscribeEvent public static void registerOverlays(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.SELECTED_ITEM_NAME, ICLib.rl("overlay_text"), (guiGraphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen != null || mc.player == null) { return; }
            HitResult mop = mc.hitResult;
            if (!(mop instanceof BlockHitResult blockHit)) { return; }
            Level level = mc.level;
            if (level == null) { return; }
            BlockEntity te = level.getBlockEntity(blockHit.getBlockPos());
            if (te instanceof BlockInterfaces.IBlockOverlayText overlay) {
                Component[] text = overlay.getOverlayText(mc.player, mop, false);
                if (text != null && text.length > 0) { drawOverlayText(guiGraphics, text); }
            }
        });
    }

    private static void drawOverlayText(GuiGraphics guiGraphics, Component[] text) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(width / 2f, height / 2f + 30, 0);
        for (int i = 0; i < text.length; i++) {
            String s = text[i].getString();
            int lineWidth = font.width(s);
            float x = -lineWidth / 2f;
            int y = i * (font.lineHeight + 5);
            guiGraphics.fill((int) x - 4, y - 2, (int) x + lineWidth + 4, y + font.lineHeight + 2, 0xAA000000);
            guiGraphics.drawString(font, s, (int) x, y, 0xFFFFFF, true);
        }
        pose.popPose();
    }

    @Override public boolean isShiftDown() { return Screen.hasShiftDown(); }

    @Override public boolean particlesVisible(Vec3 pos) { return ICClientEffects.particlesVisible(pos); }

    @Override public float attenuated(Vec3 pos, double falloff, float volume) { return ICClientEffects.attenuated(pos, falloff, volume); }

    @Override public float linearFalloff(Vec3 pos, double range) { return ICClientEffects.linearFalloff(pos, range); }

    @Override public void exhaust(Level level, BlockPos pos, Direction facing, float normSpeed, FluidStack fluid) { ICClientEffects.exhaust(level, pos, facing, normSpeed, fluid); }

    @Override public void exhaust(Level level, Vec3 smokePos, Direction facing, float normSpeed, FluidStack fluid, double speedScale, float sizeScale) { ICClientEffects.exhaust(level, smokePos, facing, normSpeed, fluid, speedScale, sizeScale); }

    @Override public void boilerExhaust(Level level, BlockPos exhaust, boolean smoking) { ICClientEffects.boilerExhaust(level, exhaust, smoking); }

    @Override public void coloredSmoke(Level level, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b, float sizeScale) { ICClientEffects.coloredSmoke(level, x, y, z, vx, vy, vz, r, g, b, sizeScale); }
}
