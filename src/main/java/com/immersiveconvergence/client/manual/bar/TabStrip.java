package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.view.ManualContext;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TabStrip {
    private static final int VISIBLE = 7;
    private static final int TAB_X = -28;
    private static final int TAB_Y = 3;
    private static final int TAB_STEP = 22;
    private static final int ACTIVE_X = -32;
    private static final int ARROW_X = -18;
    private static final int ARROW_UP_Y = -4;
    private static final int ARROW_DOWN_Y = 161;
    private static final int ARROW_W = 9;
    private static final int ARROW_H = 5;
    private final ManualContext ctx;
    private int first;
    private String activeId;

    public TabStrip(ManualContext ctx) { this.ctx = ctx; }

    public void draw(ManualCanvas c, int sx, int sy, String activeCategoryId, int mouseX, int mouseY) {
        activeId = activeCategoryId;
        List<ICManualCategory> tabs = tabs();
        clampFirst(tabs.size());
        int mx = mouseX - sx;
        int my = mouseY - sy;
        int hovered = tabAt(tabs, mx, my);
        int last = Math.min(tabs.size(), first + VISIBLE);
        for (int i = first; i < last; i++) {
            ICManualCategory category = tabs.get(i);
            boolean active = category.id().equals(activeCategoryId);
            int y = sy + TAB_Y + TAB_STEP * (i - first);
            int x = sx + (active ? ACTIVE_X : TAB_X);
            if (active) { ctx.painter().blit(ManualTextures.TAB_ACTIVE, x, y); }
            else { ctx.painter().blit(i == hovered ? ManualTextures.TAB_HOVER : ManualTextures.TAB_INACTIVE, x, y); }
            drawIcon(c, category, x + (active ? 12 : 8), y + 4);
        }
        if (tabs.size() > VISIBLE) {
            ctx.painter().blitState(ManualTextures.TAB_ARROW_UP, arrowState(first > 0, inArrow(mx, my, ARROW_UP_Y)), 3, sx + ARROW_X, sy + ARROW_UP_Y);
            boolean canDown = first + VISIBLE < tabs.size();
            ctx.painter().blitState(ManualTextures.TAB_ARROW_DOWN, arrowState(canDown, inArrow(mx, my, ARROW_DOWN_Y)), 3, sx + ARROW_X, sy + ARROW_DOWN_Y);
        }
    }

    public SpreadRef click(int sx, int sy, int mouseX, int mouseY) {
        List<ICManualCategory> tabs = tabs();
        clampFirst(tabs.size());
        int mx = mouseX - sx;
        int my = mouseY - sy;
        if (tabs.size() > VISIBLE) {
            if (inArrow(mx, my, ARROW_UP_Y)) {
                shift(tabs.size(), -1);
                return null;
            }
            if (inArrow(mx, my, ARROW_DOWN_Y)) {
                shift(tabs.size(), 1);
                return null;
            }
        }
        int index = tabAt(tabs, mx, my);
        return index < 0 ? null : SpreadRef.category(tabs.get(index).id(), 0);
    }

    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) {
        List<ICManualCategory> tabs = tabs();
        clampFirst(tabs.size());
        int index = tabAt(tabs, mouseX - sx, mouseY - sy);
        if (index < 0) { return Collections.emptyList(); }
        return Collections.singletonList(ManualText.categoryName(ctx.book().book().id(), tabs.get(index).id()));
    }

    public boolean scroll(int sx, int sy, int mouseX, int mouseY, int wheel) {
        List<ICManualCategory> tabs = tabs();
        int mx = mouseX - sx;
        int my = mouseY - sy;
        boolean over = mx >= ACTIVE_X && mx < 0 && my >= ARROW_UP_Y && my < ARROW_DOWN_Y + ARROW_H;
        if (wheel == 0 || !over || tabs.size() <= VISIBLE) { return false; }
        shift(tabs.size(), wheel > 0 ? -1 : 1);
        return true;
    }

    public void ensureVisible(String categoryId) {
        if (categoryId == null) { return; }
        List<ICManualCategory> tabs = tabs();
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).id().equals(categoryId)) {
                if (i < first) { first = i; }
                else if (i >= first + VISIBLE) { first = i - VISIBLE + 1; }
                clampFirst(tabs.size());
                return;
            }
        }
    }

    private List<ICManualCategory> tabs() {
        List<ICManualCategory> tabs = new ArrayList<>();
        for (ICManualCategory category : ctx.book().categories()) {
            for (LoadedEntry entry : ctx.book().entriesOf(category.id())) {
                if (entry.enabled()) {
                    tabs.add(category);
                    break;
                }
            }
        }
        return tabs;
    }

    private void clampFirst(int count) { first = Math.max(0, Math.min(first, count - VISIBLE)); }

    private void shift(int count, int delta) {
        first += delta;
        clampFirst(count);
    }

    private int tabAt(List<ICManualCategory> tabs, int mx, int my) {
        int row = (my - TAB_Y) / TAB_STEP;
        if (my < TAB_Y || row >= VISIBLE || first + row >= tabs.size()) { return -1; }
        boolean active = tabs.get(first + row).id().equals(activeId);
        int left = active ? ACTIVE_X : TAB_X;
        return mx >= left && mx < 0 ? first + row : -1;
    }

    private boolean inArrow(int mx, int my, int y) { return mx >= ARROW_X && mx < ARROW_X + ARROW_W && my >= y && my < y + ARROW_H; }

    private int arrowState(boolean enabled, boolean hovered) {
        if (!enabled) { return 2; }
        return hovered ? 1 : 0;
    }

    private void drawIcon(ManualCanvas c, ICManualCategory category, int x, int y) {
        ItemStack stack = stackOf(category.icon());
        if (!stack.isEmpty()) {
            c.drawItem(stack, x, y);
            return;
        }
        String name = ManualText.categoryName(ctx.book().book().id(), category.id());
        if (!name.isEmpty()) { c.drawCentered(name.substring(0, 1).toUpperCase(), x + 8, y + 4, ManualColors.TEXT); }
    }

    private static ItemStack stackOf(String itemId) {
        if (itemId == null) { return ItemStack.EMPTY; }
        Item item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
        if (item == null || item == Items.AIR) { return ItemStack.EMPTY; }
        return new ItemStack(item);
    }
}
