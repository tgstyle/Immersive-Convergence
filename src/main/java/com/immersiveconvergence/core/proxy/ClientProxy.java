package com.immersiveconvergence.core.proxy;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.block.BlockInterfaces;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.client.ConfigurableSidesModel;
import com.immersiveconvergence.api.client.StandaloneModel;
import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.api.multiblock.MultiblockDataLoader;
import com.immersiveconvergence.api.wires.ICWires;
import com.immersiveconvergence.client.gui.RotorCreativeScreen;
import com.immersiveconvergence.client.models.ICRotorModels;
import com.immersiveconvergence.client.renderer.BarrelOpenRenderer;
import com.immersiveconvergence.client.renderer.RotorCreativeRenderer;
import com.immersiveconvergence.client.util.ICClientBridge;
import com.immersiveconvergence.client.util.IfabLookPackInstaller;
import com.immersiveconvergence.client.util.ICWireClientView;
import com.immersiveconvergence.client.util.IEWireClientView;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.lib.ICLib;
import com.immersiveconvergence.core.registration.ICBlockEntities;
import com.immersiveconvergence.core.registration.ICBlocks;
import com.immersiveconvergence.core.registration.ICMenuTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = ICLib.MODID, value = Dist.CLIENT) public class ClientProxy extends CommonProxy {

    private static final List<String> MANUAL_ENTRIES = List.of("multiblock_disassembly", "clearing_tanks");

    @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
        ICBridges.installClient(new ICClientBridge());
        if (ICMods.immersiveEngineering()) { ICWires.installClient(new IEWireClientView()); }
        else { ICWires.installClient(new ICWireClientView()); }
        event.enqueueWork(() -> {
            ICManualCategory construction = ICManual.ieCategory(ICManual.CAT_CONSTRUCTION, 0);
            for (String name : MANUAL_ENTRIES) { ICManual.addEntry(construction, ICLib.rl(name)); }
            if (ICBlocks.BARREL_CREATIVE != null) { ICManual.addEntry(construction, ICLib.rl("barrel_creative")); }
            if (ICBlocks.BARREL_OPEN != null) { ICManual.addEntry(construction, ICLib.rl("open_barrel")); }
            if (ICBlocks.BARREL_STEEL != null) { ICManual.addEntry(construction, ICLib.rl("steel_barrel")); }
            if (ICBlocks.BARREL_METAL != null) { ICManual.addEntry(construction, ICLib.rl("metal_barrel")); }
            ICManual.addConfigGetter(key -> "barrel_creative.output_amount".equals(key) ? ICCommonConfig.barrelCreativeOutputAmount : null);
            MultiblockDataLoader.onReload(() -> Minecraft.getInstance().execute(ICManual::reload));
        });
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
}
