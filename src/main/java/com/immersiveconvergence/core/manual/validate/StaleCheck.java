package com.immersiveconvergence.core.manual.validate;

import com.immersiveconvergence.core.manual.format.FrontMatter;
import com.immersiveconvergence.core.manual.format.ManualDocument;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class StaleCheck {
    private static final int HASH_LENGTH = 12;

    private StaleCheck() {
    }

    static String hash(ManualDocument source) {
        FrontMatter meta = source.frontMatter();
        String text = normalize(meta.title()) + "\n" + normalize(meta.subtitle()) + "\n" + normalize(source.plainBody());
        return sha1Hex(text).substring(0, HASH_LENGTH);
    }

    public static boolean isStale(ManualDocument translation, ManualDocument source) {
        String stored = translation.frontMatter().sourceHash();
        return stored == null || !stored.equals(hash(source));
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s+", " ");
    }

    private static String sha1Hex(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) { hex.append(String.format("%02x", b & 0xff)); }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
