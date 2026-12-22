package org.xiyu.onekeyminer.legacy.core;

/** Forge clients poll this on the game thread. All times use a monotonic clock. */
public final class LegacyChainKey {
    public enum Change { NONE, ENABLE, DISABLE, REFRESH }

    private boolean active;
    private long deadline;

    public void reset() {
        active = false;
    }

    public Change update(boolean holdMode, boolean clicked, boolean down, int timeoutSeconds, long nowMillis) {
        if (holdMode) {
            if (down) {
                if (active && nowMillis < deadline) return Change.NONE;
                Change change = active ? Change.REFRESH : Change.ENABLE;
                active = true;
                deadline = nowMillis + 500;
                return change;
            }
            if (!active) return Change.NONE;
        } else if (clicked && !active) {
            active = true;
            deadline = nowMillis + timeoutSeconds * 1000L;
            return Change.ENABLE;
        } else if (!active || !clicked && nowMillis < deadline) {
            return Change.NONE;
        }
        active = false;
        return Change.DISABLE;
    }
}
