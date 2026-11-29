package com.immersiveconvergence.core.manual.nav;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SpreadHistory {
    public static final int LOG_CAP = 100;

    private final List<SpreadRef> trail = new ArrayList<>();
    private final List<SpreadRef> log = new ArrayList<>();
    private int cursor = -1;

    public void visit(SpreadRef ref) {
        while (trail.size() > cursor + 1) { trail.remove(trail.size() - 1); }
        trail.add(ref);
        cursor = trail.size() - 1;
        if (log.isEmpty() || !log.get(log.size() - 1).equals(ref)) { log.add(ref); }
        while (log.size() > LOG_CAP) { log.remove(0); }
    }

    public void replaceCurrent(SpreadRef ref) {
        if (cursor < 0) {
            trail.add(ref);
            cursor = 0;
            return;
        }
        trail.set(cursor, ref);
    }

    public SpreadRef current() { return cursor < 0 ? SpreadRef.landing() : trail.get(cursor); }

    public boolean canBack() { return cursor > 0; }

    public boolean canForward() { return cursor >= 0 && cursor < trail.size() - 1; }

    public SpreadRef back() {
        if (canBack()) { cursor--; }
        return current();
    }

    public SpreadRef forward() {
        if (canForward()) { cursor++; }
        return current();
    }

    public SpreadRef toLanding() {
        SpreadRef landing = SpreadRef.landing();
        visit(landing);
        return landing;
    }

    public List<SpreadRef> log() {
        List<SpreadRef> copy = new ArrayList<>(log);
        Collections.reverse(copy);
        return copy;
    }

    public void clear() {
        trail.clear();
        log.clear();
        cursor = -1;
    }
}
