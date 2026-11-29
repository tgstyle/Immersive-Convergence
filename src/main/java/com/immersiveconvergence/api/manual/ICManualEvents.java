package com.immersiveconvergence.api.manual;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public final class ICManualEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<Runnable> reloadListeners = new ArrayList<>();

    private ICManualEvents() {
    }

    public static void onReload(Runnable listener) { reloadListeners.add(listener); }

    public static void fireReload() {
        for (Runnable listener : reloadListeners) {
            try {
                listener.run();
            } catch (RuntimeException e) {
                LOGGER.error("Manual reload listener {} failed", listener.getClass().getName(), e);
            }
        }
    }
}
