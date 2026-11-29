package com.immersiveconvergence.api.manual;

import com.immersiveconvergence.api.util.ICLogger;

import java.util.ArrayList;
import java.util.List;

public final class ICManualEvents {
    private static final List<Runnable> reloadListeners = new ArrayList<>();

    private ICManualEvents() {
    }

    public static void onReload(Runnable listener) { reloadListeners.add(listener); }

    public static void fireReload() {
        for (Runnable listener : reloadListeners) {
            try {
                listener.run();
            } catch (RuntimeException e) {
                ICLogger.error("Manual reload listener " + listener.getClass().getName() + " failed: " + e);
            }
        }
    }
}
