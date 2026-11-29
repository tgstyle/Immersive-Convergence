package com.immersiveconvergence.client.gui;

import com.immersiveconvergence.api.util.ICLogger;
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

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.text.TextComponentTranslation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class GuiManual extends GuiScreen {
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
    private int lastMouseX;
    private int lastMouseY;

    public GuiManual(String bookId, String entryId, String anchor) {
        this.bookId = bookId;
        this.entryId = entryId;
        this.anchor = anchor;
    }

    @Override public void initGui() {
        sx = Math.max((width - PageGeometry.SPREAD_WIDTH) / 2, MIN_X);
        sy = Math.max((height - TOTAL_HEIGHT) / 2, 0);
        Keyboard.enableRepeatEvents(true);
        if (navigator != null) { return; }
        LoadedBook book = ManualRegistry.get().loaded(bookId);
        if (book == null) {
            mc.displayGuiScreen(null);
            if (mc.player != null) { mc.player.sendMessage(new TextComponentTranslation("manual.ui.nobook")); }
            return;
        }
        session = ManualSession.of(bookId);
        canvas = new ManualCanvas(mc);
        SheetPainter painter = new SheetPainter(canvas);
        navigator = new ManualNavigator(book, session, mc.fontRenderer, painter);
        field = new SearchField(mc.fontRenderer);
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

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        if (navigator == null) { return; }
        canvas.begin();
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

    @Override protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (navigator == null) { return; }
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        guard("Click", () -> click(mouseX, mouseY, button));
    }

    @Override protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (navigator == null) { return; }
        int dx = mouseX - lastMouseX;
        int dy = mouseY - lastMouseY;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        guard("Drag", () -> navigator.view().mouseDragged(sx, sy, mouseX, mouseY, button, dx, dy));
    }

    @Override protected void mouseReleased(int mouseX, int mouseY, int button) {
        if (navigator == null) { return; }
        guard("Release", () -> navigator.view().mouseReleased(sx, sy, mouseX, mouseY, button));
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (navigator == null) { return; }
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) { return; }
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        guard("Wheel", () -> {
            if (!tabs.scroll(sx, sy, mouseX, mouseY, wheel) && !navigator.view().mouseScrolled(sx, sy, mouseX, mouseY, wheel)) { navigator.turn(wheel > 0 ? -1 : 1); }
        });
    }

    @Override protected void keyTyped(char typedChar, int keyCode) {
        if (navigator == null) {
            mc.displayGuiScreen(null);
            return;
        }
        guard("Key", () -> key(typedChar, keyCode));
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (session == null) { return; }
        try { session.bookmarks().save(); }
        catch (UncheckedIOException e) { ICLogger.error("Could not save manual bookmarks: " + e.getMessage()); }
    }

    private void drawBanner(SpreadView view) {
        String title = canvas.trim(view.title(), BANNER_TEXT_MAX);
        int w = Math.max(ManualTextures.HEADER_RIBBON.w, canvas.stringWidth(title) + 2 * BANNER_TEXT_PAD);
        navigator.painter().nineSlice(ManualTextures.HEADER_RIBBON, sx + BANNER_CENTER - w / 2, sy + BANNER_Y, w, ManualTextures.HEADER_RIBBON.h);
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
        if (lines.isEmpty()) { return; }
        canvas.tooltip(lines);
        canvas.drawTooltip(mouseX, mouseY, width, height);
    }

    private void click(int mouseX, int mouseY, int button) {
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

    private void key(char typedChar, int keyCode) {
        boolean focused = field.focused();
        if (focused && keyCode != Keyboard.KEY_ESCAPE) {
            field.keyTyped(typedChar, keyCode);
            return;
        }
        switch (keyCode) {
            case Keyboard.KEY_ESCAPE:
                if (focused && !field.text().isEmpty()) {
                    field.setText("");
                    navigator.search("");
                }
                else { mc.displayGuiScreen(null); }
                return;
            case Keyboard.KEY_LEFT:
            case Keyboard.KEY_PRIOR:
                navigator.turn(-1);
                return;
            case Keyboard.KEY_RIGHT:
            case Keyboard.KEY_NEXT:
                navigator.turn(1);
                return;
            case Keyboard.KEY_BACK:
                navigator.back(false);
                return;
            case Keyboard.KEY_F:
                if (isCtrlKeyDown()) { field.focus(true); }
                return;
            default:
                if (typedChar == '/') { field.focus(true); }
        }
    }

    private void guard(String name, Runnable action) {
        try { action.run(); }
        catch (RuntimeException e) { report(name, e); }
    }

    private void report(String name, RuntimeException e) {
        if (failed.add(name)) { ICLogger.error("Manual " + name + " failed: " + e); }
    }
}
