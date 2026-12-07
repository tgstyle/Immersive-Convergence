package com.immersiveconvergence.api.client.gui;

import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import java.util.Arrays;

public final class ICNumericTextFields {
    private static final int[] ACCEPTED_KEYS = {Keyboard.KEY_NUMPAD0, Keyboard.KEY_NUMPAD1, Keyboard.KEY_NUMPAD2, Keyboard.KEY_NUMPAD3, Keyboard.KEY_NUMPAD4, Keyboard.KEY_NUMPAD5, Keyboard.KEY_NUMPAD6, Keyboard.KEY_NUMPAD7, Keyboard.KEY_NUMPAD8, Keyboard.KEY_NUMPAD9, Keyboard.KEY_0, Keyboard.KEY_1, Keyboard.KEY_2, Keyboard.KEY_3, Keyboard.KEY_4, Keyboard.KEY_5, Keyboard.KEY_6, Keyboard.KEY_7, Keyboard.KEY_8, Keyboard.KEY_9, Keyboard.KEY_BACK, Keyboard.KEY_DELETE, Keyboard.KEY_LEFT, Keyboard.KEY_RIGHT};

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

    public static boolean isAcceptedKey(int keyCode) { return Arrays.stream(ACCEPTED_KEYS).anyMatch(key -> key == keyCode); }

    public static void cycleFocus(GuiTextField... fields) {
        int next = 0;
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].isFocused()) {
                next = (i + 1) % fields.length;
                break;
            }
        }
        for (int i = 0; i < fields.length; i++) { fields[i].setFocused(i == next); }
    }

    public static void typed(char typedChar, int keyCode, GuiTextField... fields) {
        if (!isAcceptedKey(keyCode)) { return; }
        for (GuiTextField field : fields) { field.textboxKeyTyped(typedChar, keyCode); }
    }

    public static void mouseClicked(int mouseX, int mouseY, int mouseButton, GuiTextField... fields) {
        for (GuiTextField field : fields) { field.mouseClicked(mouseX, mouseY, mouseButton); }
    }
}
