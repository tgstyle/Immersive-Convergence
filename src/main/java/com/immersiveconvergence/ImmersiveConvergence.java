package com.immersiveconvergence;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.crafting.conditions.ICIEEnabledCondition;
import com.immersiveconvergence.api.integration.top.ProbeIntegration;
import com.immersiveconvergence.api.loot.LootEntryTypes;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import com.immersiveconvergence.api.util.ICProxies;
import com.immersiveconvergence.api.wires.ICWireType;
import com.immersiveconvergence.api.wires.ICWires;
import com.immersiveconvergence.common.bridge.ICBridgeService;
import com.immersiveconvergence.common.energy.wires.ICWireService;
import com.immersiveconvergence.core.config.ICClientConfig;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.integration.computercraft.ICComputerCraft;
import com.immersiveconvergence.core.integration.immersiveengineering.IEClearTanks;
import com.immersiveconvergence.core.integration.immersiveengineering.IEWireBridge;
import com.immersiveconvergence.core.integration.immersivepetroleum.IPClearTanks;
import com.immersiveconvergence.core.integration.opencomputers.ICOpenComputers;
import com.immersiveconvergence.core.proxy.CommonProxy;
import com.immersiveconvergence.core.registration.ICBlockEntities;
import com.immersiveconvergence.core.registration.ICBlocks;
import com.immersiveconvergence.core.registration.ICCreativeTab;
import com.immersiveconvergence.core.registration.ICDataComponents;
import com.immersiveconvergence.core.registration.ICItems;
import com.immersiveconvergence.core.registration.ICMenuTypes;
import com.immersiveconvergence.core.registration.ICOreWorldGen;
import com.immersiveconvergence.core.registration.ICParticles;
import com.immersiveconvergence.core.registration.ICRecipeSerializers;
import com.immersiveconvergence.core.registration.ICRegistryAliases;
import com.immersiveconvergence.core.util.ICLib;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.loading.FMLLoader;

@Mod(ICLib.MODID) public class ImmersiveConvergence {
    public static final CommonProxy proxy = FMLLoader.getDist().isClient() ? ICProxies.createClient(CommonProxy.class, "com.immersiveconvergence.core.proxy.ClientProxy") : new CommonProxy();

    public ImmersiveConvergence(IEventBus modEventBus, ModContainer container) {
        ICWires.install(new ICWireService());
        ICBridges.install(new ICBridgeService());
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::loadComplete);
        modEventBus.addListener(this::enqueueIMC);
        modEventBus.addListener(ICBlockEntities::registerCapabilities);
        if (ICMods.computerCraft()) { ICComputerCraft.init(modEventBus); }
        ICCommonConfig.logPairedOverrides();
        CommonProxy.modConstruction();
        MultiblockRegistry.init(modEventBus);
        ICBlocks.init(modEventBus);
        ICItems.init(modEventBus);
        ICDataComponents.init(modEventBus);
        ICBlockEntities.init(modEventBus);
        ICMenuTypes.init(modEventBus);
        ICParticles.init(modEventBus);
        ICOreWorldGen.init(modEventBus);
        ICCreativeTab.init(modEventBus);
        ICRecipeSerializers.init(modEventBus);
        LootEntryTypes.init(modEventBus);
        ICIEEnabledCondition.init(modEventBus);
        container.registerConfig(ModConfig.Type.COMMON, ICCommonConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ICClientConfig.SPEC);
        ICRegistryAliases.register();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (ICMods.immersiveEngineering()) {
            IEClearTanks.register();
            event.enqueueWork(IEWireBridge::registerWireTypes);
        }
        if (ICMods.immersivePetroleum()) { IPClearTanks.register(); }
        if (ICMods.openComputers()) { event.enqueueWork(ICOpenComputers::register); }
    }

    private void loadComplete(final FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            if (ICMods.immersiveEngineering()) { IEWireBridge.adoptWireTypes(); }
            ICWireType.freeze();
        });
    }

    private void enqueueIMC(final InterModEnqueueEvent event) {
        if (ModList.get().isLoaded(ProbeIntegration.MODID)) { ProbeIntegration.enqueueIMC(); }
        if (ICMods.openComputers()) { ICOpenComputers.enqueueIMC(); }
    }
}