package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;

import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public interface SpreadView {
    SpreadRef ref();

    int spreadCount();

    int spread();

    void setSpread(int spread);

    boolean showsPageArrows();

    void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial);

    boolean mouseClicked(int sx, int sy, double mouseX, double mouseY, int button);

    default void mouseDragged(int sx, int sy, double mouseX, double mouseY, int button, double dx, double dy) {}

    default void mouseReleased(int sx, int sy, double mouseX, double mouseY, int button) {}

    default boolean mouseScrolled(int sx, int sy, double mouseX, double mouseY, double delta) { return false; }

    default void onSearch(String query) {}

    default boolean wantsLiveSearch() { return true; }

    default List<String> tooltip(int sx, int sy, int mouseX, int mouseY) { return Collections.emptyList(); }

    default ItemStack itemTooltip(int mouseX, int mouseY) { return ItemStack.EMPTY; }

    String title();
}
