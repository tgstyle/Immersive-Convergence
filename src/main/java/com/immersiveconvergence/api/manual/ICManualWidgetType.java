package com.immersiveconvergence.api.manual;

import java.util.List;

public interface ICManualWidgetType {
    String id();

    ICManualWidget parse(String args);

    default ICManualWidget parse(String args, List<String> body) { return parse(args); }
}
