package com.immersiveconvergence.api.integration.jei;

import com.immersiveconvergence.api.client.gui.GuiFluidArea;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.List;

public final class JeiFluidSlots {
    private JeiFluidSlots() { }

    public static IRecipeSlotBuilder fluidSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, List<FluidStack> fluids, int capacity, int tooltipAmount, int width, int height) {
        IRecipeSlotBuilder slot = builder.addSlot(role, x, y).addIngredients(NeoForgeTypes.FLUID_STACK, fluids).setFluidRenderer(capacity, false, width, height);
        slot.addRichTooltipCallback((slotView, tooltip) -> slotView.getDisplayedIngredient(NeoForgeTypes.FLUID_STACK).ifPresent(fluid -> GuiFluidArea.fillTooltip(fluid, tooltipAmount, tooltip::add)));
        return slot;
    }
}
