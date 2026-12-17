package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.gui.ArgContainer;
import com.immersiveconvergence.common.blocks.metal.logic.RotorCreativeBlockEntity;
import com.immersiveconvergence.common.gui.RotorCreativeMenu;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ICMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ICLib.MODID);
    public static final ArgContainer<RotorCreativeBlockEntity, RotorCreativeMenu> ROTOR_CREATIVE = ArgContainer.register(REGISTER, "rotor_creative", (type, id, inv, tile) -> new RotorCreativeMenu(type, id, tile), RotorCreativeMenu::new);

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
