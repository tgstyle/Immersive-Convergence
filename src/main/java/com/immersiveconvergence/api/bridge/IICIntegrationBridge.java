package com.immersiveconvergence.api.bridge;

import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public interface IICIntegrationBridge {
    void addRenderCacheClearer(@Nonnull Runnable clearer);

    void clearRenderCaches();

    void putManualInt(@Nonnull String key, int value);

    void refreshConfig(@Nonnull FMLPreInitializationEvent event);

    @Nullable Fluid creosote();

    @Nonnull ItemStack cokeOven();

    @Nonnull List<ICFurnaceRecipe> furnaceRecipes();

    @Nonnull ItemStack preferredOre(@Nonnull String oreName);

    @Nonnull ItemStack cokeBlock();

    boolean isWireCoil(@Nonnull ItemStack stack);

    void sendServerNoSpamMessages(@Nonnull EntityPlayer player, @Nonnull ITextComponent... messages);

    void openManual(@Nullable String bookId, @Nullable String entryId, @Nullable String anchor);
}
