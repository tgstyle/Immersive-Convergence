package com.immersiveconvergence.core.manual.format;

import java.util.ArrayList;
import java.util.List;

public final class InlineParser {
    private static final char SECTION = '§';
    private static final String ESCAPABLE = "*[{\\§-#.";
    private static final String COLOR_CODES = "0123456789abcdef";
    private static final int[] PALETTE = {
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private final String line;
    private final List<ManualSpan> spans = new ArrayList<>();
    private final StringBuilder buffer = new StringBuilder();
    private int bufferBits;
    private int bufferColor = ManualSpan.DEFAULT_COLOR;
    private int markdownBits;
    private int codeBits;
    private int color = ManualSpan.DEFAULT_COLOR;
    private int pos;

    private InlineParser(String line) {
        this.line = line;
    }

    public static List<ManualSpan> parse(String line) {
        InlineParser parser = new InlineParser(line == null ? "" : line);
        parser.run();
        return parser.spans;
    }

    private void run() {
        int length = line.length();
        while (pos < length) {
            if (!tryConstruct(line.charAt(pos))) {
                appendText(String.valueOf(line.charAt(pos)));
                pos++;
            }
        }
        flush();
    }

    private boolean tryConstruct(char c) {
        switch (c) {
            case '\\': return escape();
            case '*': return emphasis();
            case '[': return link();
            case '{': return widget();
            case '<': return lineBreak();
            case SECTION: return formatCode();
            default: return false;
        }
    }

    private int bits() {
        return markdownBits | codeBits;
    }

    private void appendText(String text) {
        if (buffer.length() > 0 && (bufferBits != bits() || bufferColor != color)) { flush(); }
        if (buffer.length() == 0) {
            bufferBits = bits();
            bufferColor = color;
        }
        buffer.append(text);
    }

    private void flush() {
        if (buffer.length() > 0) {
            spans.add(ManualSpan.text(buffer.toString(), bufferBits, bufferColor));
            buffer.setLength(0);
        }
    }

    private boolean escape() {
        if (pos + 1 >= line.length() || ESCAPABLE.indexOf(line.charAt(pos + 1)) < 0) { return false; }
        appendText(String.valueOf(line.charAt(pos + 1)));
        pos += 2;
        return true;
    }

    private boolean emphasis() {
        if (line.startsWith("**", pos)) {
            if ((markdownBits & ManualSpan.BOLD) != 0) { markdownBits &= ~ManualSpan.BOLD; }
            else if (findClose(pos + 2, true) >= 0) { markdownBits |= ManualSpan.BOLD; }
            else { appendText("**"); }
            pos += 2;
            return true;
        }
        if ((markdownBits & ManualSpan.ITALIC) != 0) {
            markdownBits &= ~ManualSpan.ITALIC;
            pos++;
            return true;
        }
        if (findClose(pos + 1, false) < 0) { return false; }
        markdownBits |= ManualSpan.ITALIC;
        pos++;
        return true;
    }

    private int findClose(int from, boolean doubled) {
        int length = line.length();
        for (int j = from; j < length; j++) {
            char c = line.charAt(j);
            if (c == '\\') { j++; }
            else if (c == '*') {
                boolean pair = line.startsWith("**", j);
                if (doubled && pair || !doubled && !pair) { return j > from ? j : -1; }
                if (pair) { j++; }
            }
        }
        return -1;
    }

    private int indexOfClosingBracket(int from) {
        int length = line.length();
        for (int j = from; j < length; j++) {
            char c = line.charAt(j);
            if (c == '\\') { j++; }
            else if (c == ']') { return j; }
        }
        return -1;
    }

    private static String unescape(String raw) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length() && ESCAPABLE.indexOf(raw.charAt(i + 1)) >= 0) { c = raw.charAt(++i); }
            out.append(c);
        }
        return out.toString();
    }

    private boolean link() {
        int close = indexOfClosingBracket(pos + 1);
        if (close <= pos + 1 || close + 1 >= line.length() || line.charAt(close + 1) != '(') { return false; }
        int end = line.indexOf(')', close + 2);
        if (end < 0) { return false; }
        LinkTarget target;
        try { target = LinkTarget.parse(line.substring(close + 2, end).trim()); }
        catch (IllegalArgumentException e) { return false; }
        flush();
        spans.add(ManualSpan.link(unescape(line.substring(pos + 1, close)), target, bits(), color));
        pos = end + 1;
        return true;
    }

    private boolean widget() {
        int end = line.indexOf('}', pos + 1);
        if (end < 0) { return false; }
        WidgetSyntax syntax;
        try { syntax = WidgetSyntax.parse(line.substring(pos + 1, end)); }
        catch (IllegalArgumentException e) { return false; }
        String args = syntax.rawArgs();
        if (syntax.isBlockLevel() || args.isEmpty()) { return false; }
        ManualSpan span = widgetSpan(syntax.typeId(), args);
        if (span == null) { return false; }
        flush();
        spans.add(span);
        pos = end + 1;
        return true;
    }

    private static ManualSpan widgetSpan(String type, String args) {
        if (type.equals("key")) { return ManualSpan.key(args); }
        if (type.equals("item")) { return ManualSpan.item(args); }
        int colon = args.indexOf(':');
        String key = (colon < 0 ? args : args.substring(0, colon)).trim();
        if (key.isEmpty()) { return null; }
        String format = colon < 0 ? "" : args.substring(colon + 1).trim();
        return ManualSpan.config(key, format.isEmpty() ? null : format);
    }

    private boolean lineBreak() {
        if (!line.startsWith("<br>", pos)) { return false; }
        flush();
        spans.add(ManualSpan.lineBreak());
        pos += 4;
        return true;
    }

    private boolean formatCode() {
        if (pos + 1 >= line.length()) { return false; }
        char code = Character.toLowerCase(line.charAt(pos + 1));
        int index = COLOR_CODES.indexOf(code);
        if (index >= 0) {
            codeBits = 0;
            color = PALETTE[index];
        }
        else if (code == 'r') {
            codeBits = 0;
            color = ManualSpan.DEFAULT_COLOR;
        }
        else {
            int bit = styleBit(code);
            if (bit == 0) { return false; }
            codeBits |= bit;
        }
        pos += 2;
        return true;
    }

    private static int styleBit(char code) {
        switch (code) {
            case 'k': return ManualSpan.OBFUSCATED;
            case 'l': return ManualSpan.BOLD;
            case 'm': return ManualSpan.STRIKE;
            case 'n': return ManualSpan.UNDERLINE;
            case 'o': return ManualSpan.ITALIC;
            default: return 0;
        }
    }
}
