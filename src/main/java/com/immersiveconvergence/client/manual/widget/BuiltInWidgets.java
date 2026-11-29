package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.client.manual.widget.multiblock.MultiblockWidget;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

public final class BuiltInWidgets {
    private BuiltInWidgets() {}

    public static void register() {
        ManualRegistry registry = ManualRegistry.get();
        registry.registerWidgetType(new BoxWidget.Type());
        registry.registerWidgetType(new TableWidget.Type());
        registry.registerWidgetType(new ImageWidget.Type());
        registry.registerWidgetType(new RecipeWidget.Type());
        registry.registerWidgetType(new MultiblockWidget.Type());
    }
}
