package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.util.ICLib;

import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ICItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(ICLib.MODID);
    @Nullable public static final DeferredItem<Item> MANUAL = ICCommonConfig.manualEnabled() ? REGISTER.register("manual", ManualItem::new) : null;

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
