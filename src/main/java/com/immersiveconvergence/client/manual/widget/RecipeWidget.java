package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

import java.util.List;

public final class RecipeWidget implements ICManualWidget {
    private final WidgetSyntax syntax;
    private final String kind;
    private final String recipeId;
    private final boolean small;
    private ICLayout page;
    private boolean failed;

    private RecipeWidget(WidgetSyntax syntax) {
        this.syntax = syntax;
        List<String> args = syntax.positional();
        kind = args.isEmpty() ? "" : args.get(0);
        recipeId = args.size() > 1 ? args.get(1) : "";
        small = "small".equals(syntax.option("size"));
    }

    @Override public int height(ICLayout layout) {
        page = layout;
        return ManualRegistry.recipeHeightOf(syntax);
    }

    @Override public void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial) {
        ICRecipeRenderer renderer = renderer();
        if (renderer == null) {
            CraftingRecipeRenderer.missing(canvas, x, y, recipeId);
            return;
        }
        try { renderer.render(canvas, page, recipeId, x, y, mouseX, mouseY); }
        catch (RuntimeException e) {
            if (!failed) {
                failed = true;
                ICLogger.error("Manual recipe " + kind + " " + recipeId + " failed to render: " + e);
            }
        }
    }

    private ICRecipeRenderer renderer() {
        switch (kind) {
            case "crafting":
                return new CraftingRecipeRenderer(small);
            case "smelting":
                return new SmeltingRecipeRenderer();
            case "machine":
                return ManualRegistry.get().recipeRenderer(recipeId);
            default:
                return null;
        }
    }

    public static final class Type implements ICManualWidgetType {
        @Override public String id() { return "recipe"; }

        @Override public ICManualWidget parse(String args) { return new RecipeWidget(WidgetSyntax.parse("recipe " + args)); }
    }
}
