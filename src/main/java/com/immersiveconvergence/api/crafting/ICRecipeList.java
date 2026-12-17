package com.immersiveconvergence.api.crafting;

import java.util.ArrayList;

public final class ICRecipeList<R> extends ArrayList<R> {
    private static final long serialVersionUID = 1L;

    public int version() { return modCount; }
}
