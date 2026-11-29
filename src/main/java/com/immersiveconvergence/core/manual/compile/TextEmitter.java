package com.immersiveconvergence.core.manual.compile;

import com.immersiveconvergence.core.manual.format.InlineParser;
import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualSpan;

import java.util.List;

public final class TextEmitter {
    private static final char SECTION = '§';
    private static final int[] PALETTE = {
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };
    private static final String COLOR_CODES = "0123456789abcdef";
    private static final String STYLE_CODES = "lonmk";
    private static final int[] STYLE_BITS = {
        ManualSpan.BOLD, ManualSpan.ITALIC, ManualSpan.UNDERLINE, ManualSpan.STRIKE, ManualSpan.OBFUSCATED
    };
    private static final String LABEL_STRIP = "()[]{}*+?^$|\\";
    private static final String NAME_STRIP = ";>%";

    private final CompileEnv env;

    public TextEmitter(CompileEnv env) {
        this.env = env;
    }

    public String spans(List<ManualSpan> spans) {
        StringBuilder out = new StringBuilder();
        int style = 0;
        int color = ManualSpan.DEFAULT_COLOR;
        for (ManualSpan span : spans) {
            if (span.kind() == ManualSpan.Kind.TEXT && span.text() != null) {
                if (span.styleBits() != style || span.color() != color) {
                    if (style != 0 || color != ManualSpan.DEFAULT_COLOR) { out.append(SECTION).append('r'); }
                    appendFormat(out, span.styleBits(), span.color());
                    style = span.styleBits();
                    color = span.color();
                }
                out.append(span.text());
            }
            else { out.append(special(span)); }
        }
        return out.toString();
    }

    private static void appendFormat(StringBuilder out, int style, int color) {
        int index = paletteIndex(color);
        if (index >= 0) { out.append(SECTION).append(COLOR_CODES.charAt(index)); }
        for (int i = 0; i < STYLE_BITS.length; i++) {
            if ((style & STYLE_BITS[i]) != 0) { out.append(SECTION).append(STYLE_CODES.charAt(i)); }
        }
    }

    private static int paletteIndex(int color) {
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == color) { return i; }
        }
        return -1;
    }

    private String special(ManualSpan span) {
        switch (span.kind()) {
            case BREAK: return "<br>";
            case LINK: return link(span);
            case ITEM: return env.itemName(span.key() != null ? span.key() : span.text());
            case KEY: return env.keybind(span.key());
            case CONFIG: return config(span);
            default: return span.text() == null ? "" : span.text();
        }
    }

    private static String link(ManualSpan span) {
        LinkTarget target = span.target();
        String entry = target == null || target.entry() == null ? "" : target.entry();
        String anchor = target == null || target.anchor() == null ? "" : target.anchor();
        return "@{" + entry + "#" + anchor + "|" + sanitizeLabel(span.text() == null ? "" : span.text()) + "}";
    }

    private String config(ManualSpan span) {
        String value = env.config(span.key(), span.format());
        if (value != null) { return value; }
        env.warn("config " + span.key() + " unresolved");
        return span.key();
    }

    public String block(ManualBlock block) {
        String text = spans(block.spans());
        switch (block.kind()) {
            case HEADING: return SECTION + "l" + text + SECTION + "r" + "<br>";
            case LIST_ITEM: return indent(block.depth() * 2) + block.marker() + " " + text;
            default: return text;
        }
    }

    private static String indent(int count) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) { out.append(' '); }
        return out.toString();
    }

    public String box(ManualBlock widget) {
        List<String> positional = widget.widget().positional();
        boolean warning = !positional.isEmpty() && positional.get(0).equals("warning");
        String title = positional.size() > 1 ? String.join(" ", positional.subList(1, positional.size())) : warning ? "Warning" : "Tip";
        StringBuilder out = new StringBuilder();
        out.append(SECTION).append(warning ? '4' : '2').append(SECTION).append('l').append(title).append(SECTION).append('r');
        for (String line : widget.body()) {
            if (line.trim().isEmpty()) { continue; }
            out.append("<br>").append(spans(InlineParser.parse(line)));
        }
        return out.toString();
    }

    public String cell(String raw) {
        return spans(InlineParser.parse(raw)).replace("%", "%%");
    }

    public static String sanitizeLabel(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (LABEL_STRIP.indexOf(c) < 0) { out.append(c); }
        }
        return out.toString();
    }

    public static String sanitizeName(String s) {
        StringBuilder out = new StringBuilder();
        String label = sanitizeLabel(s);
        for (int i = 0; i < label.length(); i++) {
            char c = label.charAt(i);
            if (NAME_STRIP.indexOf(c) < 0) { out.append(c); }
        }
        return out.toString().trim().replaceAll(" {2,}", " ");
    }

    public static String openFormat(String ieText) {
        char color = 0;
        StringBuilder styles = new StringBuilder();
        for (int i = 0; i + 1 < ieText.length(); i++) {
            if (ieText.charAt(i) != SECTION) { continue; }
            char code = ieText.charAt(i + 1);
            if (code == 'r') {
                color = 0;
                styles.setLength(0);
            }
            else if (COLOR_CODES.indexOf(code) >= 0) {
                color = code;
                styles.setLength(0);
            }
            else if (STYLE_CODES.indexOf(code) >= 0 && styles.indexOf(String.valueOf(code)) < 0) { styles.append(code); }
            i++;
        }
        StringBuilder out = new StringBuilder();
        if (color != 0) { out.append(SECTION).append(color); }
        for (int i = 0; i < styles.length(); i++) { out.append(SECTION).append(styles.charAt(i)); }
        return out.toString();
    }
}
