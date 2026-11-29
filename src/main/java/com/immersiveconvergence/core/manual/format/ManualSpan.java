package com.immersiveconvergence.core.manual.format;

public final class ManualSpan {
    public static final int BOLD = 1;
    public static final int ITALIC = 2;
    public static final int UNDERLINE = 4;
    public static final int STRIKE = 8;
    public static final int OBFUSCATED = 16;
    public static final int DEFAULT_COLOR = -1;

    public enum Kind { TEXT, LINK, CONFIG, KEY, ITEM, BREAK }

    private final Kind kind;
    private final String text;
    private final int styleBits;
    private final int color;
    private final LinkTarget target;
    private final String key;
    private final String format;

    private ManualSpan(Kind kind, String text, int styleBits, int color, LinkTarget target, String key, String format) {
        this.kind = kind;
        this.text = text;
        this.styleBits = styleBits;
        this.color = color;
        this.target = target;
        this.key = key;
        this.format = format;
    }

    public static ManualSpan text(String text, int styleBits, int color) {
        return new ManualSpan(Kind.TEXT, text, styleBits, color, null, null, null);
    }

    public static ManualSpan link(String text, LinkTarget target, int styleBits, int color) {
        return new ManualSpan(Kind.LINK, text, styleBits, color, target, null, null);
    }

    public static ManualSpan config(String key, String format) {
        return new ManualSpan(Kind.CONFIG, null, 0, DEFAULT_COLOR, null, key, format);
    }

    public static ManualSpan key(String name) {
        return new ManualSpan(Kind.KEY, null, 0, DEFAULT_COLOR, null, name, null);
    }

    public static ManualSpan item(String id) {
        return new ManualSpan(Kind.ITEM, id, 0, DEFAULT_COLOR, null, null, null);
    }

    public static ManualSpan itemPiece(String shown, String id, int styleBits, int color) {
        return new ManualSpan(Kind.ITEM, shown, styleBits, color, null, id, null);
    }

    public static ManualSpan lineBreak() {
        return new ManualSpan(Kind.BREAK, null, 0, DEFAULT_COLOR, null, null, null);
    }

    public Kind kind() {
        return kind;
    }

    public String text() {
        return text;
    }

    public int styleBits() {
        return styleBits;
    }

    public int color() {
        return color;
    }

    public LinkTarget target() {
        return target;
    }

    public String key() {
        return key;
    }

    public String format() {
        return format;
    }
}
