package com.immersiveconvergence.api.manual;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;

import java.util.Collections;
import java.util.List;

public interface ICManualWidget {
    int height(ICLayout layout);

    void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial);

    default boolean mouseClicked(int x, int y, int mouseX, int mouseY, int button) { return false; }

    default void mouseDragged(int x, int y, int mouseX, int mouseY, int button, int dx, int dy) {}

    default void mouseReleased(int x, int y, int mouseX, int mouseY, int button) {}

    default boolean mouseScrolled(int x, int y, int mouseX, int mouseY, int delta) { return false; }

    default String searchText() { return ""; }

    default List<String> tooltip(int x, int y, int mouseX, int mouseY) { return Collections.emptyList(); }
}
