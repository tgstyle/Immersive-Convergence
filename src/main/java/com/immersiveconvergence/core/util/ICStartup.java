package com.immersiveconvergence.core.util;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.multiblock.ICTickingRegistry;
import com.immersiveconvergence.api.multiblock.QueueProcessor;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.api.util.ICResources;
import com.immersiveconvergence.api.wires.ICWires;
import com.immersiveconvergence.common.blocks.types.ICBlockType_MetalBarrel;
import com.immersiveconvergence.common.bridge.ICBridgeService;
import com.immersiveconvergence.common.energy.wires.ICWireService;
import com.immersiveconvergence.common.event.ICTickingService;
import com.immersiveconvergence.common.util.RdplBridge;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.registration.ICRegistryRemaps;
import com.immersiveconvergence.core.registration.ICTileRemaps;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Config.Type;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ICStartup {
    public static void configure(FMLPreInitializationEvent event) {
        ICLogger.logger = event.getModLog();
        ICBridges.install(new ICBridgeService());
        ConfigManager.sync(ImmersiveConvergence.MODID, Type.INSTANCE);
        ICMods.init(ICCommonConfig.experimental.disableImmersiveEngineering);
        logPairedOverrides();
        if (ICCommonConfig.experimental.disableImmersiveEngineering) { ICLogger.logger.warn("Experimental: disableImmersiveEngineering is on, so Immersive Engineering and Immersive Petroleum are being treated as absent. Their recipes, multiblocks and placed blocks will not work. You said you can replace the needed recipes and NBT data yourself."); }
        if (ICResources.deferToRdpl()) { RdplBridge.registerDataFolders("recipes_multiblocks", "multiblocks"); }
        ICResources.migrateToRdpl();
    }

    public static void installServices() {
        ICWires.install(new ICWireService());
        QueueProcessor.queueEnabled = () -> ICCommonConfig.multiblocks.disassemblyMode == ICCommonConfig.DisassemblyMode.PROCESS_QUEUE;
        MinecraftForge.EVENT_BUS.register(ICRegistryRemaps.class);
        if (ICBlockType_MetalBarrel.anyEnabled()) { ICRegistryRemaps.renameBlockAndItem("immersivetech:metal_barrel", "immersiveconvergence:metal_barrel"); }
        if (ICCommonConfig.formationToolEnabled()) { ICRegistryRemaps.rename(ICRegistryRemaps.ITEMS, "immersivetech:formation_tool", "immersiveconvergence:formation_tool"); }
        ICTileRemaps.register();
        ICTickingService ticking = new ICTickingService();
        ICTickingRegistry.install(ticking);
        MinecraftForge.EVENT_BUS.register(ticking);
    }

    private static void logPairedOverrides() {
        if (ICMods.paired()) {
            if (!ICCommonConfig.Blocks.barrels.barrel_creative_enable) { logOverride("Creative Barrel", "barrel_creative_enable", "false"); }
            if (!ICCommonConfig.Blocks.barrels.barrel_open_enable) { logOverride("Open Barrel", "barrel_open_enable", "false"); }
            if (!ICCommonConfig.Blocks.barrels.barrel_steel_enable) { logOverride("Steel Barrel", "barrel_steel_enable", "false"); }
            if (!ICCommonConfig.tools.formationTool_enable) { logOverride("Formation Tool", "formationTool_enable", "false"); }
        }
        if (ICCommonConfig.Blocks.barrels.barrel_metal_registration == ICCommonConfig.RegistrationMode.FALSE && ICCommonConfig.Blocks.barrels.barrel_metal_registration.registers()) { logOverride("Metal Barrel", "barrel_metal_registration", "FALSE"); }
        if (ICCommonConfig.creative.energySource == ICCommonConfig.RegistrationMode.FALSE && ICCommonConfig.creative.energySource.registers()) { logOverride("Creative Energy Source", "creative.energySource", "FALSE"); }
        if (ICCommonConfig.manual.registration == ICCommonConfig.RegistrationMode.FALSE && ICCommonConfig.manual.registration.registers()) { logOverride("Immersive Manual", "manual.registration", "FALSE"); }
    }

    private static void logOverride(String name, String setting, String value) {
        ICLogger.logger.warn("{} is required by {} and cannot be disabled; ignoring {}={} in the config.", name, ICMods.pairedNames(), setting, value);
    }
}
