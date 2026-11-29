package com.immersiveconvergence.api.manual;

import com.immersiveconvergence.api.multiblock.MultiblockHandler.IMultiblock;

import javax.annotation.Nullable;

public final class ICManualPage {
    public enum Kind { TEXT, MULTIBLOCK, CRAFTING, IMAGE, WIDGET }

    private final Kind kind;
    private final String key;
    private final IMultiblock multiblock;
    private final String typeId;
    private final String args;
    private final Object[] arguments;

    private ICManualPage(Kind kind, String key, @Nullable IMultiblock multiblock, @Nullable String typeId, @Nullable String args, Object... arguments) {
        this.kind = kind;
        this.key = key;
        this.multiblock = multiblock;
        this.typeId = typeId;
        this.args = args;
        this.arguments = arguments;
    }

    public static ICManualPage text(String key) { return new ICManualPage(Kind.TEXT, key, null, null, null); }

    public static ICManualPage multiblock(String key, IMultiblock multiblock) { return new ICManualPage(Kind.MULTIBLOCK, key, multiblock, null, null); }

    public static ICManualPage crafting(String key, Object... stacks) { return new ICManualPage(Kind.CRAFTING, key, null, null, null, stacks); }

    public static ICManualPage image(String key, String... images) { return new ICManualPage(Kind.IMAGE, key, null, null, null, (Object[])images); }

    public static ICManualPage widget(String typeId, String args) { return new ICManualPage(Kind.WIDGET, null, null, typeId, args); }

    public Kind kind() { return kind; }

    public String key() { return key; }

    @Nullable public IMultiblock multiblock() { return multiblock; }

    @Nullable public String typeId() { return typeId; }

    @Nullable public String args() { return args; }

    public Object[] arguments() { return arguments; }
}
