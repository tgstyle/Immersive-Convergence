package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.items.FormationToolItem;
import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.util.ICLib;

import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ICItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, ICLib.MODID);
    @Nullable public static final RegistryObject<Item> MANUAL = ICCommonConfig.manualEnabled() ? REGISTER.register("manual", ManualItem::new) : null;

    @Nullable public static final RegistryObject<Item> FORMATION_TOOL = ICCommonConfig.formationToolEnabled() ? REGISTER.register("formation_tool", FormationToolItem::new) : null;

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
