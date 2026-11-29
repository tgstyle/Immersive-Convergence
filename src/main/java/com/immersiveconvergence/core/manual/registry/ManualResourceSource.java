package com.immersiveconvergence.core.manual.registry;

import java.io.InputStream;
import java.util.List;

public interface ManualResourceSource {
    List<String> list(String modId, String folder, String extension);

    InputStream open(String modId, String path);

    List<String> namespaces();
}
