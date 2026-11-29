package com.immersiveconvergence.core.manual.format;

public final class LinkTarget {
    private final String entry;
    private final String anchor;

    private LinkTarget(String entry, String anchor) {
        this.entry = entry;
        this.anchor = anchor;
    }

    public static LinkTarget parse(String raw) {
        if (raw == null || raw.isEmpty()) { throw new IllegalArgumentException("Empty link target"); }
        int hash = raw.indexOf('#');
        if (hash < 0) { return new LinkTarget(raw, null); }
        String entry = hash == 0 ? null : raw.substring(0, hash);
        String anchor = raw.substring(hash + 1);
        if (entry == null && anchor.isEmpty()) { throw new IllegalArgumentException("Link target has neither entry nor anchor: " + raw); }
        return new LinkTarget(entry, anchor.isEmpty() ? null : anchor);
    }

    public String entry() {
        return entry;
    }

    public String anchor() {
        return anchor;
    }

    public boolean sameEntry() {
        return entry == null;
    }

    @Override public String toString() {
        return (entry == null ? "" : entry) + (anchor == null ? "" : "#" + anchor);
    }
}
