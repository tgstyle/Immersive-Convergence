package com.immersiveconvergence.core.manual.compile;

import com.immersiveconvergence.api.manual.ICManualPage;

import java.util.Collections;
import java.util.List;

public final class CompiledPage {

    public enum Kind { TEXT, CRAFTING, SMELTING, TABLE, IMAGE, MULTIBLOCK, CODE }

    private final Kind kind;
    private final String text;
    private final List<String> ids;
    private final String[][] rows;
    private final Object[] args;
    private final ICManualPage source;

    private CompiledPage(Kind kind, String text, List<String> ids, String[][] rows, Object[] args, ICManualPage source) {
        this.kind = kind;
        this.text = text;
        this.ids = Collections.unmodifiableList(ids);
        this.rows = rows;
        this.args = args;
        this.source = source;
    }

    public static CompiledPage text(String text) {
        return new CompiledPage(Kind.TEXT, text, Collections.emptyList(), null, null, null);
    }

    public static CompiledPage crafting(String text, List<String> ids) {
        return new CompiledPage(Kind.CRAFTING, text, ids, null, null, null);
    }

    public static CompiledPage smelting(String text, List<String> ids) {
        return new CompiledPage(Kind.SMELTING, text, ids, null, null, null);
    }

    public static CompiledPage table(String text, String[][] rows) {
        return new CompiledPage(Kind.TABLE, text, Collections.emptyList(), rows, null, null);
    }

    public static CompiledPage image(String text, String path, int drawW, int drawH) {
        return new CompiledPage(Kind.IMAGE, text, Collections.singletonList(path), null, new Object[] {drawW, drawH}, null);
    }

    public static CompiledPage multiblock(String text, String multiblockId) {
        return new CompiledPage(Kind.MULTIBLOCK, text, Collections.singletonList(multiblockId), null, null, null);
    }

    public static CompiledPage code(String text, Object[] args, ICManualPage source) {
        return new CompiledPage(Kind.CODE, text, Collections.emptyList(), null, args, source);
    }

    public Kind kind() {
        return kind;
    }

    public String text() {
        return text;
    }

    public List<String> ids() {
        return ids;
    }

    public String[][] rows() {
        return rows;
    }

    public Object[] args() {
        return args;
    }

    public ICManualPage source() {
        return source;
    }

    public int drawW() {
        return kind == Kind.IMAGE ? (Integer) args[0] : 0;
    }

    public int drawH() {
        return kind == Kind.IMAGE ? (Integer) args[1] : 0;
    }

    public CompiledPage withText(String newText) {
        return new CompiledPage(kind, newText, ids, rows, args, source);
    }
}
