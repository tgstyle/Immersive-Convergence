package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.core.lib.ICLib;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ICItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, ICLib.MODID);
    public static final RegistryObject<Item> MANUAL = REGISTER.register("manual", ManualItem::new);

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
