package com.immersiveconvergence.client.manual.gfx;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.core.manual.format.ManualSpan;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

public final class RunDrawer {
    private static final int HIT_HEIGHT = 9;
    private static final String COLOR_CODES = "0123456789abcdefABCDEF";

    private final ICCanvas canvas;

    public RunDrawer(ICCanvas canvas) { this.canvas = canvas; }

    public int draw(List<ManualSpan> runs, int[] sources, int blockIndex, int x, int y, Set<Long> deadLinks, int mouseX, int mouseY, List<LineDrawer.LinkHit> hits, List<LineDrawer.ItemHit> itemHits, ItemIcon icon) {
        int cursor = x;
        for (int i = 0; i < runs.size(); i++) {
            ManualSpan run = runs.get(i);
            if (run.kind() == ManualSpan.Kind.BREAK) { continue; }
            boolean link = run.kind() == ManualSpan.Kind.LINK;
            boolean item = run.kind() == ManualSpan.Kind.ITEM;
            String shown = run.kind() == ManualSpan.Kind.TEXT || link || item ? run.text() : ManualText.display(run);
            if (shown == null || shown.isEmpty()) { continue; }
            int bits = link ? run.styleBits() | ManualSpan.UNDERLINE : run.styleBits();
            String styled = styled(shown, bits);
            int width = canvas.stringWidth(styled);
            int color = run.color() == ManualSpan.DEFAULT_COLOR ? ManualColors.TEXT : run.color();
            if (link) {
                boolean dead = i < sources.length && deadLinks != null && deadLinks.contains(((long) blockIndex << 32) | (sources[i] & 0xffffffffL));
                LineDrawer.LinkHit hit = new LineDrawer.LinkHit(cursor, y, width, HIT_HEIGHT, run.target(), dead);
                if (dead) { color = ManualColors.DEAD; }
                else { color = hit.contains(mouseX, mouseY) ? ManualColors.LINK_HOVER : ManualColors.LINK; }
                if (hits != null) { hits.add(hit); }
            }
            if (item && shown.startsWith(ManualText.ICON_PREFIX)) {
                ItemStack stack = ManualText.stack(run.key());
                if (icon != null) { icon.draw(stack, cursor, y); }
                if (itemHits != null) { itemHits.add(new LineDrawer.ItemHit(cursor, y, width, HIT_HEIGHT, stack)); }
            }
            canvas.drawString(styled, cursor, y, color);
            cursor += width;
        }
        return cursor;
    }

    private static String prefix(int bits) {
        StringBuilder prefix = new StringBuilder();
        if ((bits & ManualSpan.BOLD) != 0) { prefix.append("§l"); }
        if ((bits & ManualSpan.ITALIC) != 0) { prefix.append("§o"); }
        if ((bits & ManualSpan.UNDERLINE) != 0) { prefix.append("§n"); }
        if ((bits & ManualSpan.STRIKE) != 0) { prefix.append("§m"); }
        if ((bits & ManualSpan.OBFUSCATED) != 0) { prefix.append("§k"); }
        return prefix.toString();
    }

    private static String styled(String text, int bits) {
        String prefix = prefix(bits);
        if (prefix.isEmpty()) { return text; }
        StringBuilder out = new StringBuilder(prefix);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(c);
            if (c == '§' && i + 1 < text.length()) {
                char code = text.charAt(i + 1);
                out.append(code);
                i++;
                if (COLOR_CODES.indexOf(code) >= 0) { out.append(prefix); }
            }
        }
        return out.toString();
    }

    public interface ItemIcon {
        void draw(ItemStack stack, int x, int y);
    }
}
