package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.recipes.ManualRecipeSerializer;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ICRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ICLib.MODID);
    public static final DeferredHolder<RecipeSerializer<?>, ManualRecipeSerializer> MANUAL_BOOK = REGISTER.register("manual_book", ManualRecipeSerializer::new);

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
