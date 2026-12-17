package com.immersiveconvergence.api.util;

public final class ICProxies {
    private ICProxies() {}

    public static <T> T createClient(Class<T> proxyType, String clientClassName) {
        try {
            return proxyType.cast(Class.forName(clientClassName).getDeclaredConstructor().newInstance());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
