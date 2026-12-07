package com.immersiveconvergence.api.block;

public final class ICSlabFamily<E extends Enum<E> & ICBlockBase.IBlockEnum> {
    public final ICBlockBase<?> full;
    public final Class<E> types;
    public final ICBlockSlab<E> bottom;
    public final ICBlockSlab<E> top;
    public final ICBlockSlab<E> doubleSlab;

    public ICSlabFamily(ICBlockBase<E> full, String name) { this(full, full.property.getValueClass(), name); }

    public ICSlabFamily(ICBlockBase<?> full, Class<E> types, String name) {
        this.full = full;
        this.types = types;
        this.bottom = new ICBlockSlab<>(this, name, ICBlockSlab.Kind.BOTTOM, ICItemSlab.class);
        this.top = new ICBlockSlab<>(this, name + "_top", ICBlockSlab.Kind.TOP, ICItemBlockBase.class);
        this.doubleSlab = new ICBlockSlab<>(this, name + "_double", ICBlockSlab.Kind.DOUBLE, ICItemBlockBase.class);
    }
}
