package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.core.manual.format.ManualDocument;

import java.util.List;
import java.util.Map;

public record CodeContent(List<ICManualCategory> categories, Map<String, ManualDocument> documents) {}
