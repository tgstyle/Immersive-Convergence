package com.immersiveconvergence.core.manual.nav;

import java.util.Objects;

public final class SpreadRef {
    public enum Kind { LANDING, CATEGORY, INDEX, ENTRY, SEARCH, HISTORY, MATERIALS }

    private static final SpreadRef LANDING = new SpreadRef(Kind.LANDING, null, null, 0);

    private final Kind kind;
    private final String id;
    private final String query;
    private final int page;

    private SpreadRef(Kind kind, String id, String query, int page) {
        this.kind = kind;
        this.id = id;
        this.query = query;
        this.page = Math.max(0, page);
    }

    public static SpreadRef landing() { return LANDING; }

    public static SpreadRef category(String categoryId, int page) { return new SpreadRef(Kind.CATEGORY, categoryId, null, page); }

    public static SpreadRef index(int page) { return new SpreadRef(Kind.INDEX, null, null, page); }

    public static SpreadRef entry(String entryId, int spread) { return new SpreadRef(Kind.ENTRY, entryId, null, spread); }

    public static SpreadRef search(String query, int page) { return new SpreadRef(Kind.SEARCH, null, query, page); }

    public static SpreadRef history(int page) { return new SpreadRef(Kind.HISTORY, null, null, page); }

    public static SpreadRef materials(String multiblockId, int page) { return new SpreadRef(Kind.MATERIALS, multiblockId, null, page); }

    public Kind kind() { return kind; }

    public String id() { return id; }

    public String query() { return query; }

    public int page() { return page; }

    public boolean sameView(SpreadRef other) { return other != null && kind == other.kind && Objects.equals(id, other.id) && Objects.equals(query, other.query); }

    @Override
    public boolean equals(Object o) {
        if (this == o) { return true; }
        if (!(o instanceof SpreadRef)) { return false; }
        SpreadRef other = (SpreadRef) o;
        return page == other.page && sameView(other);
    }

    @Override
    public int hashCode() { return Objects.hash(kind, id, query, page); }

    @Override
    public String toString() { return "SpreadRef[" + kind + ", id=" + id + ", query=" + query + ", page=" + page + "]"; }
}
