package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.lib.ICLib;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import javax.annotation.Nullable;

public class ICItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(ICLib.MODID);
    @Nullable public static final DeferredItem<Item> MANUAL = ICCommonConfig.manualEnabled() ? REGISTER.register("manual", ManualItem::new) : null;

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
