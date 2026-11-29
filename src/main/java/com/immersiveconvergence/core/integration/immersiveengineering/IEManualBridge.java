package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.manual.ICManualPage;
import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.common.IEIntegrationBridge;

import blusunrize.immersiveengineering.api.ManualPageMultiblock;
import blusunrize.lib.manual.IManualPage;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualPages;
import blusunrize.lib.manual.ManualUtils;

import javax.annotation.Nullable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IEManualBridge {
    private static final Pattern CONFIG_TAG = Pattern.compile("<config;i;([^;>]+)>");

    private IEManualBridge() {}

    private static void publishConfig(@Nullable String key) {
        if (key == null) { return; }
        Matcher matcher = CONFIG_TAG.matcher(ManualUtils.attemptStringTranslation("ie.manual.entry.%s", key));
        while (matcher.find()) {
            Object value = ICManualTokens.configValue(matcher.group(1));
            if (value instanceof Number) { IEIntegrationBridge.putManualInt(matcher.group(1), ((Number) value).intValue()); }
        }
    }

    public static IManualPage build(ManualInstance manual, ICManualPage page) {
        publishConfig(page.key());
        switch (page.kind()) {
            case TEXT: return new ManualPages.Text(manual, page.key());
            case CRAFTING: return new ManualPages.Crafting(manual, page.key(), page.arguments());
            case IMAGE: return new ManualPages.Image(manual, page.key(), toStrings(page.arguments()));
            case MULTIBLOCK: {
                ICMultiblock multiblock = page.multiblock();
                return multiblock == null ? null : new ManualPageMultiblock(manual, page.key(), IEMultiblockBridge.adapt(multiblock));
            }
            default: return null;
        }
    }

    private static String[] toStrings(Object[] arguments) {
        String[] images = new String[arguments.length];
        for (int i = 0; i < arguments.length; i++) { images[i] = String.valueOf(arguments[i]); }
        return images;
    }
}
