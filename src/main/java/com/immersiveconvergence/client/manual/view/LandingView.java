package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.Region;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LandingView implements SpreadView {
    private static final int PER_PAGE = 8;
    private static final int COLUMNS = 2;
    private static final int LEFT_X = 15;
    private static final int RIGHT_X = PageGeometry.RIGHT_X;
    private static final int TOP_Y = 33;
    private static final int BLURB_WIDTH = 116;
    private static final int BLURB_LINES = 6;
    private static final int BUTTON_Y = 112;
    private static final int INDEX_X = 15;
    private static final int HISTORY_X = 75;
    private static final int BUTTON_W = 56;
    private static final int BUTTON_H = 14;
    private static final int ICON_W = 12;
    private static final int CELL_W = 56;
    private static final int CELL_H = 28;
    private static final int PITCH_X = 60;
    private static final int PITCH_Y = 32;
    private static final int NAME_X = 24;
    private static final int NAME_WIDTH = 29;
    private static final float NAME_SCALE = 2F / 3F;

    private final ManualContext ctx;
    private final List<ICManualCategory> categories = new ArrayList<>();
    private final List<ItemStack> icons = new ArrayList<>();
    private int page;

    public LandingView(ManualContext ctx, int page) {
        this.ctx = ctx;
        LoadedBook book = ctx.book();
        for (ICManualCategory category : book.categories()) {
            if (hasEnabledEntry(book, category.id())) {
                categories.add(category);
                icons.add(ManualText.stack(category.icon()));
            }
        }
        this.page = clampPage(page);
    }

    @Override
    public SpreadRef ref() { return SpreadRef.landing(); }

    @Override
    public int spreadCount() { return Math.max(1, (categories.size() + PER_PAGE - 1) / PER_PAGE); }

    @Override
    public int spread() { return page; }

    @Override
    public void setSpread(int spread) { this.page = clampPage(spread); }

    @Override
    public boolean showsPageArrows() { return categories.size() > PER_PAGE; }

    @Override
    public void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) {
        String key = ctx.book().book().landingKey();
        if (key != null && I18n.exists(key)) { canvas.drawWrapped(I18n.get(key), sx + LEFT_X, sy + TOP_Y, BLURB_WIDTH, ManualColors.TEXT, BLURB_LINES); }
        drawButton(canvas, ManualTextures.LANDING_INDEX, sx + INDEX_X, sy + BUTTON_Y, I18n.get("manual.ui.index"), mouseX, mouseY);
        drawButton(canvas, ManualTextures.LANDING_HISTORY, sx + HISTORY_X, sy + BUTTON_Y, I18n.get("manual.ui.history"), mouseX, mouseY);
        int first = page * PER_PAGE;
        int last = Math.min(categories.size(), first + PER_PAGE);
        for (int i = first; i < last; i++) {
            drawCell(canvas, sx, sy, i, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int sx, int sy, double mouseX, double mouseY, int button) {
        if (button != 0) { return false; }
        if (inside(mouseX, mouseY, sx + INDEX_X, sy + BUTTON_Y, BUTTON_W, BUTTON_H)) {
            ctx.open(SpreadRef.index(0));
            return true;
        }
        if (inside(mouseX, mouseY, sx + HISTORY_X, sy + BUTTON_Y, BUTTON_W, BUTTON_H)) {
            ctx.open(SpreadRef.history(0));
            return true;
        }
        int hit = cellAt(sx, sy, mouseX, mouseY);
        if (hit < 0) { return false; }
        ctx.open(SpreadRef.category(categories.get(hit).id(), 0));
        return true;
    }

    @Override
    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) {
        int hit = cellAt(sx, sy, mouseX, mouseY);
        if (hit < 0) { return Collections.emptyList(); }
        String name = nameOf(categories.get(hit));
        if (ctx.font().width(name) <= NAME_WIDTH / NAME_SCALE) { return Collections.emptyList(); }
        return Collections.singletonList(name);
    }

    @Override
    public String title() { return bookTitle(ctx.book().book()); }

    static String bookTitle(ICBook book) {
        String key = book.titleKey();
        return key != null && I18n.exists(key) ? I18n.get(key) : book.id();
    }

    private void drawButton(ManualCanvas canvas, Region region, int x, int y, String label, int mouseX, int mouseY) {
        ctx.painter().blitState(region, hoverState(inside(mouseX, mouseY, x, y, BUTTON_W, BUTTON_H)), 3, x, y);
        canvas.drawCentered(label, x + ICON_W + (BUTTON_W - ICON_W) / 2, y + (BUTTON_H - canvas.fontHeight()) / 2, ManualColors.TEXT);
    }

    private void drawCell(ManualCanvas canvas, int sx, int sy, int index, int mouseX, int mouseY) {
        int local = index - page * PER_PAGE;
        int x = sx + RIGHT_X + local % COLUMNS * PITCH_X;
        int y = sy + TOP_Y + local / COLUMNS * PITCH_Y;
        ctx.painter().blitState(ManualTextures.CATEGORY_CELL, hoverState(inside(mouseX, mouseY, x, y, CELL_W, CELL_H)), 3, x, y);
        ItemStack icon = icons.get(index);
        if (!icon.isEmpty()) { canvas.drawItem(icon, x + 6, y + 6); }
        drawName(canvas, nameOf(categories.get(index)), x + NAME_X, y);
    }

    private void drawName(ManualCanvas canvas, String name, int x, int y) {
        if (canvas.stringWidth(name) <= NAME_WIDTH) {
            canvas.drawString(name, x, y + (CELL_H - canvas.fontHeight()) / 2, ManualColors.TEXT);
            return;
        }
        String text = canvas.trim(name, Math.round(NAME_WIDTH / NAME_SCALE));
        canvas.graphics().pose().pushPose();
        canvas.translate(x, y + (CELL_H - canvas.fontHeight() * NAME_SCALE) / 2);
        canvas.scale(NAME_SCALE);
        canvas.drawString(text, 0, 0, ManualColors.TEXT);
        canvas.graphics().pose().popPose();
    }

    private int cellAt(int sx, int sy, double mouseX, double mouseY) {
        int relX = (int) Math.floor(mouseX - sx - RIGHT_X);
        int relY = (int) Math.floor(mouseY - sy - TOP_Y);
        if (relX < 0 || relY < 0) { return -1; }
        int column = relX / PITCH_X;
        int row = relY / PITCH_Y;
        if (column >= COLUMNS || relX % PITCH_X >= CELL_W || relY % PITCH_Y >= CELL_H) { return -1; }
        int index = page * PER_PAGE + row * COLUMNS + column;
        return row < PER_PAGE / COLUMNS && index < categories.size() ? index : -1;
    }

    private String nameOf(ICManualCategory category) {
        return ManualText.categoryName(ctx.book().book().id(), category.id());
    }

    private int clampPage(int value) { return Math.clamp(value, 0, Math.max(0, spreadCount() - 1)); }

    private static int hoverState(boolean hover) { return hover ? (Minecraft.getInstance().mouseHandler.isLeftPressed() ? 2 : 1) : 0; }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private static boolean hasEnabledEntry(LoadedBook book, String categoryId) {
        for (LoadedEntry entry : book.entriesOf(categoryId)) {
            if (entry.enabled()) { return true; }
        }
        return false;
    }
}
