package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.core.lib.ICLib;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ICItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(ICLib.MODID);
    public static final DeferredItem<Item> MANUAL = REGISTER.register("manual", ManualItem::new);

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
