package com.immersiveconvergence.client.gui;

import com.immersiveconvergence.client.manual.ManualNavigator;
import com.immersiveconvergence.client.manual.ManualSession;
import com.immersiveconvergence.client.manual.bar.BookmarkRibbon;
import com.immersiveconvergence.client.manual.bar.BottomBar;
import com.immersiveconvergence.client.manual.bar.PageNav;
import com.immersiveconvergence.client.manual.bar.SearchField;
import com.immersiveconvergence.client.manual.bar.TabStrip;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.client.manual.view.EntryView;
import com.immersiveconvergence.client.manual.view.SpreadView;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nonnull;

public class ManualScreen extends Screen {
    private static final int BANNER_CENTER = 136;
    private static final int BANNER_Y = 13;
    private static final int BANNER_TEXT_Y = 4;
    private static final int BANNER_TEXT_PAD = 7;
    private static final int BANNER_TEXT_MAX = 200;
    private static final int TOTAL_HEIGHT = 196;
    private static final int MIN_X = 32;

    private final String bookId;
    private final String entryId;
    private final String anchor;
    private final Set<String> failed = new HashSet<>();
    private ManualSession session;
    private ManualNavigator navigator;
    private ManualCanvas canvas;
    private SearchField field;
    private TabStrip tabs;
    private BottomBar bottom;
    private PageNav pageNav;
    private BookmarkRibbon bookmarks;
    private String lastActive;
    private int sx;
    private int sy;

    public ManualScreen(String bookId, String entryId, String anchor) {
        super(Component.empty());
        this.bookId = bookId;
        this.entryId = entryId;
        this.anchor = anchor;
    }

    @Override protected void init() {
        sx = Math.max((width - PageGeometry.SPREAD_WIDTH) / 2, MIN_X);
        sy = Math.max((height - TOTAL_HEIGHT) / 2, 0);
        if (navigator != null) { return; }
        Minecraft mc = Minecraft.getInstance();
        LoadedBook book = ManualRegistry.get().loaded(bookId);
        if (book == null) {
            mc.setScreen(null);
            if (mc.player != null) { mc.player.sendSystemMessage(Component.translatable("manual.ui.nobook")); }
            return;
        }
        session = ManualSession.of(bookId);
        canvas = new ManualCanvas(mc);
        SheetPainter painter = new SheetPainter(canvas);
        navigator = new ManualNavigator(book, session, mc.font, painter);
        field = new SearchField(mc.font);
        field.listener(new SearchField.Listener() {
            @Override public void changed(String text) { navigator.search(text); }

            @Override public void submit(String text) { navigator.searchSubmit(text); }
        });
        tabs = new TabStrip(navigator);
        bottom = new BottomBar(navigator, field);
        pageNav = new PageNav(navigator);
        bookmarks = new BookmarkRibbon(navigator, session.bookmarks());
        navigator.start(entryId, anchor);
    }

    @Override public void renderBackground(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) { renderTransparentBackground(graphics); }

    @Override public void render(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        if (navigator == null) { return; }
        canvas.begin(graphics);
        SheetPainter painter = navigator.painter();
        guard("Spread", () -> painter.blit(ManualTextures.SPREAD, sx, sy));
        if (!(navigator.view() instanceof EntryView)) { guard("Banner", () -> drawBanner(navigator.view())); }
        guard("TabStrip", () -> drawTabs(mouseX, mouseY));
        guard("View", () -> navigator.drawView(canvas, sx, sy, mouseX, mouseY, partialTicks));
        SpreadView current = navigator.view();
        guard("BookmarkRibbon", () -> bookmarks.draw(sx, sy, navigator.view().ref(), mouseX, mouseY));
        guard("BottomBar", () -> bottom.draw(canvas, sx, sy, navigator.canBack(), navigator.canForward(), mouseX, mouseY));
        guard("PageNav", () -> pageNav.draw(canvas, sx, sy, current.spread(), current.spreadCount(), current.showsPageArrows(), mouseX, mouseY));
        guard("Tooltip", () -> drawTooltip(current, mouseX, mouseY));
        canvas.end();
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (navigator == null) { return false; }
        guard("Click", () -> click(mouseX, mouseY, button));
        return true;
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (navigator == null) { return false; }
        guard("Drag", () -> navigator.view().mouseDragged(sx, sy, mouseX, mouseY, button, dx, dy));
        return true;
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (navigator == null) { return false; }
        guard("Release", () -> navigator.view().mouseReleased(sx, sy, mouseX, mouseY, button));
        return true;
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (navigator == null || scrollY == 0) { return false; }
        guard("Wheel", () -> {
            if (!tabs.scroll(sx, sy, mouseX, mouseY, scrollY) && !navigator.view().mouseScrolled(sx, sy, mouseX, mouseY, scrollY)) { navigator.turn(scrollY > 0 ? -1 : 1); }
        });
        return true;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (navigator == null) {
            onClose();
            return true;
        }
        guard("Key", () -> key(keyCode));
        return true;
    }

    @Override public boolean charTyped(char typedChar, int modifiers) {
        if (navigator == null) { return false; }
        if (field.focused()) { return field.charTyped(typedChar); }
        if (typedChar == '/') { field.focus(true); }
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void removed() {
        if (session == null) { return; }
        try { session.bookmarks().save(); }
        catch (UncheckedIOException e) { ICLib.IC_LOGGER.error("Could not save manual bookmarks: {}", e.getMessage()); }
    }

    private void drawBanner(SpreadView view) {
        String title = canvas.trim(view.title(), BANNER_TEXT_MAX);
        int w = Math.max(ManualTextures.HEADER_RIBBON.w(), canvas.stringWidth(title) + 2 * BANNER_TEXT_PAD);
        navigator.painter().nineSlice(ManualTextures.HEADER_RIBBON, sx + BANNER_CENTER - w / 2, sy + BANNER_Y, w, ManualTextures.HEADER_RIBBON.h());
        canvas.drawCentered(title, sx + BANNER_CENTER, sy + BANNER_Y + BANNER_TEXT_Y, ManualColors.BANNER_TEXT);
    }

    private void drawTabs(int mouseX, int mouseY) {
        String active = navigator.activeCategoryId();
        if (!Objects.equals(active, lastActive)) {
            tabs.ensureVisible(active);
            lastActive = active;
        }
        tabs.draw(canvas, sx, sy, active, mouseX, mouseY);
    }

    private void drawTooltip(SpreadView view, int mouseX, int mouseY) {
        List<String> lines = view.tooltip(sx, sy, mouseX, mouseY);
        if (lines.isEmpty()) { lines = tabs.tooltip(sx, sy, mouseX, mouseY); }
        if (lines.isEmpty()) { lines = bottom.tooltip(sx, sy, mouseX, mouseY); }
        if (lines.isEmpty()) { lines = bookmarks.tooltip(sx, sy, mouseX, mouseY, navigator.shiftDown()); }
        if (lines.isEmpty()) { canvas.tooltip(view.itemTooltip(mouseX, mouseY)); }
        else { canvas.tooltip(lines); }
        canvas.drawTooltip(mouseX, mouseY);
    }

    private void click(double mouseX, double mouseY, int button) {
        SpreadRef target = bookmarks.click(sx, sy, mouseX, mouseY, button, navigator.shiftDown(), navigator.view().ref());
        if (target != null) {
            navigator.open(target);
            return;
        }
        if (button == 0) {
            target = tabs.click(sx, sy, mouseX, mouseY);
            if (target != null) {
                navigator.open(target);
                return;
            }
        }
        int hit = bottom.click(sx, sy, mouseX, mouseY, button, navigator.canBack(), navigator.canForward());
        if (hit != BottomBar.NONE) {
            bottomAction(hit);
            return;
        }
        SpreadView view = navigator.view();
        int delta = button == 0 ? pageNav.click(sx, sy, view.spread(), view.spreadCount(), view.showsPageArrows(), mouseX, mouseY) : 0;
        if (delta != 0) { navigator.turn(delta); }
        else { navigator.clickView(sx, sy, mouseX, mouseY, button); }
    }

    private void bottomAction(int hit) {
        switch (hit) {
            case BottomBar.BACK:
                navigator.back(navigator.shiftDown());
                break;
            case BottomBar.FORWARD:
                navigator.forward();
                break;
            case BottomBar.HOME:
                navigator.open(SpreadRef.landing());
                break;
            case BottomBar.INDEX:
                navigator.open(SpreadRef.index(0));
                break;
            case BottomBar.HISTORY:
                navigator.open(SpreadRef.history(0));
                break;
            default:
                break;
        }
    }

    private void key(int keyCode) {
        boolean focused = field.focused();
        if (focused && keyCode != InputConstants.KEY_ESCAPE) {
            field.keyPressed(keyCode);
            return;
        }
        switch (keyCode) {
            case InputConstants.KEY_ESCAPE:
                if (focused && !field.text().isEmpty()) {
                    field.setText("");
                    navigator.search("");
                }
                else { onClose(); }
                return;
            case InputConstants.KEY_LEFT:
            case InputConstants.KEY_PAGEUP:
                navigator.turn(-1);
                return;
            case InputConstants.KEY_RIGHT:
            case InputConstants.KEY_PAGEDOWN:
                navigator.turn(1);
                return;
            case InputConstants.KEY_BACKSPACE:
                navigator.back(false);
                return;
            case InputConstants.KEY_F:
                if (hasControlDown()) { field.focus(true); }
                return;
            default:
                break;
        }
    }

    private void guard(String name, Runnable action) {
        try { action.run(); }
        catch (RuntimeException e) { report(name, e); }
    }

    private void report(String name, RuntimeException e) {
        if (failed.add(name)) { ICLib.IC_LOGGER.error("Manual {} failed: {}", name, e.toString()); }
    }
}
