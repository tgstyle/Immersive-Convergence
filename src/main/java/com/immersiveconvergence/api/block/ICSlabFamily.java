package com.immersiveconvergence.api.block;

import java.util.function.Supplier;

public final class ICSlabFamily<E extends Enum<E> & ICBlockBase.IBlockEnum> {
    public final ICBlockBase<?> full;
    public final Class<E> types;
    public final ICBlockSlab<E> slab;

    public ICSlabFamily(ICBlockBase<E> full, String name) { this(full, full.property.getValueClass(), name); }

    public ICSlabFamily(ICBlockBase<?> full, Class<E> types, String name) { this(full, types, name, ICTileEntitySlab::new); }

    public ICSlabFamily(ICBlockBase<?> full, Class<E> types, String name, Supplier<? extends ICTileEntitySlab> tileFactory) {
        this.full = full;
        this.types = types;
        this.slab = new ICBlockSlab<>(full, types, name, tileFactory);
    }
}
