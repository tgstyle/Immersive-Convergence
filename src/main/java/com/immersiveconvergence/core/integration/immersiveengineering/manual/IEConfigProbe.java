package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import blusunrize.immersiveengineering.common.Config;

import java.util.Map;

public final class IEConfigProbe {
    private IEConfigProbe() {}

    public static boolean has(char letter, String key) {
        Map<String, ?> map = mapFor(letter);
        return map != null && map.containsKey(key);
    }

    public static Object value(String key) {
        for (char letter : new char[] {'b', 'i', 'I', 'd', 'D'}) {
            Map<String, ?> map = mapFor(letter);
            if (map != null && map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    private static Map<String, ?> mapFor(char letter) {
        switch (letter) {
            case 'b':
                return Config.manual_bool;
            case 'i':
                return Config.manual_int;
            case 'I':
                return Config.manual_intA;
            case 'd':
                return Config.manual_double;
            case 'D':
                return Config.manual_doubleA;
            default:
                return null;
        }
    }
}
