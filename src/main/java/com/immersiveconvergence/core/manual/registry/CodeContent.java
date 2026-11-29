package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.core.manual.format.ManualDocument;

import java.util.List;
import java.util.Map;

public final class CodeContent {
    private final List<ICManualCategory> categories;
    private final Map<String, ManualDocument> documents;

    public CodeContent(List<ICManualCategory> categories, Map<String, ManualDocument> documents) {
        this.categories = categories;
        this.documents = documents;
    }

    public List<ICManualCategory> categories() { return categories; }

    public Map<String, ManualDocument> documents() { return documents; }
}
