package com.immersiveconvergence.api.client.gui;

public final class ICNumericTextFields {
    private ICNumericTextFields() {}

    public static int parseInt(String text) {
        try { return Integer.parseInt(text); }
        catch (NumberFormatException e) { return 0; }
    }

    public static boolean isValidInt(String text) {
        if (text.isEmpty() || text.equals("-")) { return true; }
        try {
            Integer.parseInt(text);
            return true;
        }
        catch (NumberFormatException e) { return false; }
    }
}
