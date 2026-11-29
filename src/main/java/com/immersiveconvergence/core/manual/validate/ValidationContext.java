package com.immersiveconvergence.core.manual.validate;

import java.util.Set;

public interface ValidationContext {

    boolean entryMissing(String entryId);

    boolean categoryExists(String id);

    boolean widgetTypeKnown(String typeId);

    boolean recipeTypeKnown(String type);

    boolean imageExists(String path);

    boolean configKeyKnown(String key);

    boolean multiblockKnown(String id);

    boolean itemKnown(String id);

    boolean keyKnown(String name);

    Set<String> anchorsOf(String entryId);
}
