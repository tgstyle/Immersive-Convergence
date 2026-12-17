package com.immersiveconvergence.common.bridge;

import com.immersiveconvergence.api.bridge.IICIntegrationBridge;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;
import com.immersiveconvergence.client.integration.immersiveengineering.IEManualOpener;
import com.immersiveconvergence.core.integration.immersiveengineering.IEChatBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEIntegrationBridge;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class ICIntegrationBridge implements IICIntegrationBridge {
    @Override public void addRenderCacheClearer(@Nonnull Runnable clearer) { IEIntegrationBridge.addRenderCacheClearer(clearer); }

    @Override public void clearRenderCaches() { IEIntegrationBridge.clearRenderCaches(); }

    @Override public void putManualInt(@Nonnull String key, int value) { IEIntegrationBridge.putManualInt(key, value); }

    @Override public void refreshConfig(@Nonnull FMLPreInitializationEvent event) { IEIntegrationBridge.refreshConfig(event); }

    @Override @Nullable public Fluid creosote() { return IEIntegrationBridge.creosote(); }

    @Override @Nonnull public ItemStack cokeOven() { return IEIntegrationBridge.cokeOven(); }

    @Override @Nonnull public List<ICFurnaceRecipe> furnaceRecipes() { return IEIntegrationBridge.furnaceRecipes(); }

    @Override @Nonnull public ItemStack preferredOre(@Nonnull String oreName) { return IEIntegrationBridge.preferredOre(oreName); }

    @Override @Nonnull public ItemStack cokeBlock() { return IEIntegrationBridge.cokeBlock(); }

    @Override public boolean isWireCoil(@Nonnull ItemStack stack) { return IEIntegrationBridge.isWireCoil(stack); }

    @Override public void sendServerNoSpamMessages(@Nonnull EntityPlayer player, @Nonnull ITextComponent... messages) { IEChatBridge.sendServerNoSpamMessages(player, messages); }

    @Override public void openManual(@Nullable String bookId, @Nullable String entryId, @Nullable String anchor) { IEManualOpener.open(bookId, entryId, anchor); }
}
