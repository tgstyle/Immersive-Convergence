package com.immersiveconvergence.core.manual.registry;

import javax.annotation.Nullable;

public interface ManualOpener {
    void open(String bookId, @Nullable String entryId, @Nullable String anchor);
}
