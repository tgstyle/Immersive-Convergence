package com.immersiveconvergence.api.integration.jei;

import com.immersiveconvergence.api.client.gui.GuiFluidArea;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nonnull;

public final class JeiGuiHandlers {
    private JeiGuiHandlers() { }

    public static IGuiClickableArea clickableArea(Rect2i area, RecipeType<?>... types) {
        return new IGuiClickableArea() {
            @Override @Nonnull public Rect2i getArea() { return area; }
            @Override public void getTooltip(@Nonnull ITooltipBuilder tooltip) { tooltip.add(Component.translatable("jei.tooltip.show.recipes")); }
            @Override public void onClick(@Nonnull IFocusFactory focusFactory, @Nonnull IRecipesGui recipesGui) { recipesGui.showTypes(List.of(types)); }
        };
    }

    public static IGuiClickableArea tankClickableArea(Rect2i area, IFluidTank tank, RecipeType<?>... types) {
        return new IGuiClickableArea() {
            @Override @Nonnull public Rect2i getArea() { return area; }
            @Override public void getTooltip(@Nonnull ITooltipBuilder tooltip) {
                GuiFluidArea.fillTooltip(tank.getFluid(), tank.getCapacity(), tooltip::add);
                tooltip.add(Component.translatable("jei.tooltip.show.recipes"));
            }
            @Override public void onClick(@Nonnull IFocusFactory focusFactory, @Nonnull IRecipesGui recipesGui) { recipesGui.showTypes(List.of(types)); }
        };
    }

    public static <S extends AbstractContainerScreen<?>> void register(IGuiHandlerRegistration registration, Class<S> screenClass, Function<S, List<IGuiClickableArea>> areas, IngredientUnderMouse<S> underMouse) {
        registration.addGuiContainerHandler(screenClass, new IGuiContainerHandler<>() {
            @Override @SuppressWarnings("removal") @Nonnull public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(@Nonnull S gui, double mouseX, double mouseY) { return underMouse.at(gui, mouseX, mouseY); }

            @Override @Nonnull public Collection<IGuiClickableArea> getGuiClickableAreas(@Nonnull S gui, double mouseX, double mouseY) { return areas.apply(gui); }
        });
    }

    public static <S extends AbstractContainerScreen<?>> void register(IGuiHandlerRegistration registration, Class<S> screenClass, Function<S, List<IGuiClickableArea>> areas) { register(registration, screenClass, areas, (gui, mouseX, mouseY) -> Optional.empty()); }

    public static Optional<IClickableIngredient<?>> fluidUnderMouse(IIngredientManager ingredients, AbstractContainerScreen<?> gui, double mouseX, double mouseY, Rect2i relativeArea, FluidStack fluid) {
        if (fluid.getAmount() <= 0) { return Optional.empty(); }
        return underMouse(ingredients, NeoForgeTypes.FLUID_STACK, gui, mouseX, mouseY, relativeArea, fluid);
    }

    public static Optional<IClickableIngredient<?>> itemUnderMouse(IIngredientManager ingredients, AbstractContainerScreen<?> gui, double mouseX, double mouseY, Rect2i relativeArea, ItemStack stack) {
        if (stack.isEmpty()) { return Optional.empty(); }
        return underMouse(ingredients, VanillaTypes.ITEM_STACK, gui, mouseX, mouseY, relativeArea, stack);
    }

    private static <T> Optional<IClickableIngredient<?>> underMouse(IIngredientManager ingredients, IIngredientType<T> type, AbstractContainerScreen<?> gui, double mouseX, double mouseY, Rect2i relativeArea, T ingredient) {
        int relX = (int) (mouseX - gui.getGuiLeft());
        int relY = (int) (mouseY - gui.getGuiTop());
        if (!relativeArea.contains(relX, relY)) { return Optional.empty(); }
        Rect2i screenArea = new Rect2i(gui.getGuiLeft() + relativeArea.getX(), gui.getGuiTop() + relativeArea.getY(), relativeArea.getWidth(), relativeArea.getHeight());
        return ingredients.createTypedIngredient(type, ingredient, false).map(typed -> new IClickableIngredient<T>() {
            @Override @Nonnull public ITypedIngredient<T> getTypedIngredient() { return typed; }

            @Override @Nonnull public Rect2i getArea() { return screenArea; }
        });
    }

    @FunctionalInterface public interface IngredientUnderMouse<S extends AbstractContainerScreen<?>> {
        Optional<IClickableIngredient<?>> at(S gui, double mouseX, double mouseY);
    }
}
