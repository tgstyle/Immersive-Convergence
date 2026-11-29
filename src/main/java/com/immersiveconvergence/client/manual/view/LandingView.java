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
import com.immersiveconvergence.core.manual.registry.ManualRecipes;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;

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
    private static final int NAME_WIDTH = 30;
    private static final int NAME_LINES = 3;
    private static final float[] NAME_SCALES = {1F, 2F / 3F, 1F / 2F, 0.47F};

    private final ManualContext ctx;
    private final List<ICManualCategory> categories = new ArrayList<>();
    private final List<ItemStack> icons = new ArrayList<>();
    private final boolean[] trimmedNames;
    private int page;

    public LandingView(ManualContext ctx, int page) {
        this.ctx = ctx;
        LoadedBook book = ctx.book();
        for (ICManualCategory category : book.categories()) {
            if (hasEnabledEntry(book, category.id())) {
                categories.add(category);
                icons.add(ManualRecipes.icon(category.icon()));
            }
        }
        trimmedNames = new boolean[categories.size()];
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
        if (key != null && I18n.hasKey(key)) { canvas.drawWrapped(I18n.format(key), sx + LEFT_X, sy + TOP_Y, BLURB_WIDTH, ManualColors.TEXT, BLURB_LINES); }
        drawButton(canvas, ManualTextures.LANDING_INDEX, sx + INDEX_X, sy + BUTTON_Y, I18n.format("manual.ui.index"), mouseX, mouseY);
        drawButton(canvas, ManualTextures.LANDING_HISTORY, sx + HISTORY_X, sy + BUTTON_Y, I18n.format("manual.ui.history"), mouseX, mouseY);
        int first = page * PER_PAGE;
        int last = Math.min(categories.size(), first + PER_PAGE);
        for (int i = first; i < last; i++) {
            drawCell(canvas, sx, sy, i, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int sx, int sy, int mouseX, int mouseY, int button) {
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
        if (!trimmedNames[hit]) { return Collections.emptyList(); }
        return Collections.singletonList(nameOf(categories.get(hit)));
    }

    @Override
    public String title() { return bookTitle(ctx.book().book()); }

    static String bookTitle(ICBook book) {
        String key = book.titleKey();
        return key != null && I18n.hasKey(key) ? I18n.format(key) : book.id();
    }

    private void drawButton(ManualCanvas canvas, Region region, int x, int y, String label, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, x, y, BUTTON_W, BUTTON_H);
        int state = hover ? (Mouse.isButtonDown(0) ? 2 : 1) : 0;
        ctx.painter().blitState(region, state, 3, x, y);
        canvas.drawCentered(label, x + ICON_W + (BUTTON_W - ICON_W) / 2, y + (BUTTON_H - canvas.fontHeight()) / 2, ManualColors.TEXT);
    }

    private void drawCell(ManualCanvas canvas, int sx, int sy, int index, int mouseX, int mouseY) {
        int local = index - page * PER_PAGE;
        int x = sx + RIGHT_X + local % COLUMNS * PITCH_X;
        int y = sy + TOP_Y + local / COLUMNS * PITCH_Y;
        boolean hover = inside(mouseX, mouseY, x, y, CELL_W, CELL_H);
        int state = hover ? (Mouse.isButtonDown(0) ? 2 : 1) : 0;
        ctx.painter().blitState(ManualTextures.CATEGORY_CELL, state, 3, x, y);
        ItemStack icon = icons.get(index);
        if (!icon.isEmpty()) { canvas.drawItem(icon, x + 6, y + 6); }
        drawName(canvas, index, x + NAME_X, y);
    }

    private void drawName(ManualCanvas canvas, int index, int x, int y) {
        NameLayout layout = layout(canvas, nameOf(categories.get(index)));
        trimmedNames[index] = layout.trimmed;
        float lineHeight = canvas.fontHeight() * layout.scale;
        float top = y + (CELL_H - lineHeight * layout.lines.size()) / 2F;
        for (int i = 0; i < layout.lines.size(); i++) {
            float lineY = top + i * lineHeight;
            if (layout.scale == 1F) { canvas.drawString(layout.lines.get(i), x, (int) lineY, ManualColors.TEXT); }
            else { canvas.drawScaled(layout.lines.get(i), x, lineY, layout.scale, ManualColors.TEXT); }
        }
    }

    private static NameLayout layout(ManualCanvas canvas, String name) {
        String[] words = name.trim().split("\\s+");
        for (int i = 0; i < NAME_SCALES.length - 1; i++) {
            NameLayout fit = wrap(canvas, words, NAME_SCALES[i], false);
            if (fit != null) { return fit; }
        }
        return wrap(canvas, words, NAME_SCALES[NAME_SCALES.length - 1], true);
    }

    private static NameLayout wrap(ManualCanvas canvas, String[] words, float scale, boolean last) {
        int maxWidth = Math.round(NAME_WIDTH / scale);
        int maxLines = Math.min(NAME_LINES, (int) (CELL_H / (canvas.fontHeight() * scale)));
        List<String> lines = new ArrayList<>();
        boolean trimmed = false;
        String current = "";
        for (String word : words) {
            if (canvas.stringWidth(word) > maxWidth) {
                if (!last) { return null; }
                word = canvas.trim(word, maxWidth);
                trimmed = true;
            }
            String joined = current.isEmpty() ? word : current + " " + word;
            if (current.isEmpty() || canvas.stringWidth(joined) <= maxWidth) { current = joined; }
            else {
                lines.add(current);
                current = word;
            }
        }
        lines.add(current);
        if (lines.size() > maxLines) {
            if (!last) { return null; }
            String rest = String.join(" ", lines.subList(maxLines - 1, lines.size()));
            lines = new ArrayList<>(lines.subList(0, maxLines - 1));
            lines.add(canvas.trim(rest, maxWidth));
            trimmed = true;
        }
        return new NameLayout(lines, scale, trimmed);
    }

    private static final class NameLayout {
        private final List<String> lines;
        private final float scale;
        private final boolean trimmed;

        private NameLayout(List<String> lines, float scale, boolean trimmed) {
            this.lines = lines;
            this.scale = scale;
            this.trimmed = trimmed;
        }
    }

    private int cellAt(int sx, int sy, int mouseX, int mouseY) {
        int relX = mouseX - sx - RIGHT_X;
        int relY = mouseY - sy - TOP_Y;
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

    private int clampPage(int value) { return Math.max(0, Math.min(value, spreadCount() - 1)); }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private static boolean hasEnabledEntry(LoadedBook book, String categoryId) {
        for (LoadedEntry entry : book.entriesOf(categoryId)) {
            if (entry.enabled()) { return true; }
        }
        return false;
    }

}
