package com.immersiveconvergence.core.manual.compile;

import java.util.Set;

public interface CompileEnv {

    int wrap(String ieText, int width);

    int tableHeight(String[][] rows, String text);

    String itemName(String id);

    boolean entryCompiled(String name);

    String config(String key, String format);

    String keybind(String name);

    Set<String> takenNames();

    String codeTitle(String id);

    boolean ensureCategoryKey(String bookId, String rawCategory, String category);

    void warn(String message);
}
