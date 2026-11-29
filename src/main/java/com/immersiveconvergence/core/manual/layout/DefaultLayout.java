package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.api.manual.client.ICLayout;

public final class DefaultLayout implements ICLayout {
    private final FontMetrics metrics;

    public DefaultLayout(FontMetrics metrics) { this.metrics = metrics; }

    @Override public int lineHeight() { return PageGeometry.LINE_HEIGHT; }

    @Override public int textWidth(String text) { return metrics.width(text); }
}
