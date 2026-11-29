package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;

import java.util.Collections;
import java.util.List;

public interface SpreadView {
    SpreadRef ref();

    int spreadCount();

    int spread();

    void setSpread(int spread);

    boolean showsPageArrows();

    void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial);

    boolean mouseClicked(int sx, int sy, int mouseX, int mouseY, int button);

    default void mouseDragged(int sx, int sy, int mouseX, int mouseY, int button, int dx, int dy) {}

    default void mouseReleased(int sx, int sy, int mouseX, int mouseY, int button) {}

    default boolean mouseScrolled(int sx, int sy, int mouseX, int mouseY, int delta) { return false; }

    default void onSearch(String query) {}

    default boolean wantsLiveSearch() { return true; }

    default List<String> tooltip(int sx, int sy, int mouseX, int mouseY) { return Collections.emptyList(); }

    String title();
}
