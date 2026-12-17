package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.core.manual.registry.ManualRecipes;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ICLib.MODID, value = Dist.CLIENT) public final class ManualRecipeEvents {
    private ManualRecipeEvents() {}

    @SubscribeEvent public static void onRecipesUpdated(RecipesUpdatedEvent event) { ManualRecipes.clear(); }
}
