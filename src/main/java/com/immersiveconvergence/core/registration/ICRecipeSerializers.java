package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.recipes.ManualRecipeSerializer;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ICRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ICLib.MODID);
    public static final RegistryObject<ManualRecipeSerializer> MANUAL_BOOK = REGISTER.register("manual_book", ManualRecipeSerializer::new);

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
