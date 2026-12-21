package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public class ICCreativeTab {
    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ICLib.MODID);

    static { REGISTER.register("main", () -> new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(ICBlocks.ROTOR_CREATIVE.get()))
            .title(Component.translatable("itemGroup." + ICLib.MODID))
            .displayItems((params, output) -> {
                for (ICBlocks.ICBlockEntry<?> entry : ICBlocks.ICBlockEntry.ALL_ENTRIES) { output.accept(new ItemStack(entry.get())); }
                if (ICItems.FORMATION_TOOL != null) { output.accept(ICItems.FORMATION_TOOL.get()); }
                if (ICItems.MANUAL != null) { output.accept(ICItems.MANUAL.get()); }
            })
            .build()); }

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
