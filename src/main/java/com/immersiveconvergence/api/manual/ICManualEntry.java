package com.immersiveconvergence.api.manual;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class ICManualEntry {
    private final String id;
    private final String category;
    private final int order;
    private final String iconItemId;
    private final BooleanSupplier enabled;
    private final List<ICManualPage> pages;

    private ICManualEntry(String id, String category, int order, @Nullable String iconItemId,
                          BooleanSupplier enabled, List<ICManualPage> pages) {
        this.id = id;
        this.category = category;
        this.order = order;
        this.iconItemId = iconItemId;
        this.enabled = enabled;
        this.pages = Collections.unmodifiableList(new ArrayList<>(pages));
    }

    public static Builder builder(String id) { return new Builder(id); }

    public String id() { return id; }

    public String category() { return category; }

    public int order() { return order; }

    @Nullable public String icon() { return iconItemId; }

    public BooleanSupplier enabled() { return enabled; }

    public List<ICManualPage> pages() { return pages; }

    public static final class Builder {
        private final String id;
        private String category;
        private int order = 1000;
        private String iconItemId;
        private BooleanSupplier enabled = () -> true;
        private final List<ICManualPage> pages = new ArrayList<>();

        private Builder(String id) { this.id = id; }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder order(int order) {
            this.order = order;
            return this;
        }

        public Builder icon(String itemId) {
            this.iconItemId = itemId;
            return this;
        }

        public Builder enabled(BooleanSupplier enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder page(ICManualPage page) {
            this.pages.add(page);
            return this;
        }

        public ICManualEntry build() {
            if (category == null) { throw new IllegalStateException("Manual entry " + id + " has no category"); }
            return new ICManualEntry(id, category, order, iconItemId, enabled, pages);
        }
    }
}
