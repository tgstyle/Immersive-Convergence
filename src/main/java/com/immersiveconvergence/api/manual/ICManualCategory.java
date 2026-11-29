package com.immersiveconvergence.api.manual;

import javax.annotation.Nullable;

public final class ICManualCategory {
    private final String id;
    private final int order;
    private final String iconItemId;

    public ICManualCategory(String id, int order, @Nullable String iconItemId) {
        this.id = id;
        this.order = order;
        this.iconItemId = iconItemId;
    }

    public static ICManualCategory of(String id) { return new ICManualCategory(id, 1000, null); }

    public String id() { return id; }

    public int order() { return order; }

    @Nullable public String icon() { return iconItemId; }
}
