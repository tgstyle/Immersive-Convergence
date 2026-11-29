package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.util.List;

public interface WidgetSizer {
    int FULL_PAGE = 0;
    int SPREAD = -1;

    int height(WidgetSyntax syntax, List<String> body);
}
