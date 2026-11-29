package com.immersiveconvergence.api.manual;

import javax.annotation.Nullable;

public final class ICBook {
    private final String id;
    private final String titleKey;
    private final String landingKey;
    private final int color;

    private ICBook(String id, @Nullable String titleKey, @Nullable String landingKey, int color) {
        this.id = id;
        this.titleKey = titleKey;
        this.landingKey = landingKey;
        this.color = color;
    }

    public static Builder builder(String modId) { return new Builder(modId); }

    public String id() { return id; }

    @Nullable public String titleKey() { return titleKey; }

    @Nullable public String landingKey() { return landingKey; }

    public int color() { return color; }

    public static final class Builder {
        private final String modId;
        private String titleKey;
        private String landingKey;
        private int color;

        private Builder(String modId) { this.modId = modId; }

        public Builder title(String langKey) {
            this.titleKey = langKey;
            return this;
        }

        public Builder landing(String langKey) {
            this.landingKey = langKey;
            return this;
        }

        public Builder color(int rgb) {
            this.color = rgb;
            return this;
        }

        public ICBook build() {
            if (titleKey == null) { throw new IllegalStateException("Manual book " + modId + " has no title"); }
            return new ICBook(modId, titleKey, landingKey, color);
        }
    }
}
