package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import blusunrize.lib.manual.SpecialManualElement;

import javax.annotation.Nullable;

public record IEPage(String text, @Nullable SpecialManualElement element) {}
