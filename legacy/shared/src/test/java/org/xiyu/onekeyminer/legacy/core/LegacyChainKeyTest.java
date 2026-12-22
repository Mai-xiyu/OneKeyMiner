package org.xiyu.onekeyminer.legacy.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.xiyu.onekeyminer.legacy.core.LegacyChainKey.Change.*;

class LegacyChainKeyTest {
    private final LegacyChainKey key = new LegacyChainKey();

    @Test
    void holdRefreshesEveryHalfSecondAndReleasesOnce() {
        assertEquals(NONE, key.update(true, false, false, 60, 0));
        assertEquals(ENABLE, key.update(true, true, true, 60, 10));
        assertEquals(NONE, key.update(true, true, true, 60, 509));
        assertEquals(REFRESH, key.update(true, false, true, 60, 510));
        assertEquals(DISABLE, key.update(true, false, false, 60, 511));
        assertEquals(NONE, key.update(true, false, false, 60, 512));
    }

    @Test
    void toggleEndsOnSecondPressOrConfiguredDeadline() {
        assertEquals(ENABLE, key.update(false, true, true, 2, 0));
        assertEquals(NONE, key.update(false, false, false, 2, 1999));
        assertEquals(DISABLE, key.update(false, false, false, 2, 2000));
        assertEquals(ENABLE, key.update(false, true, true, 2, 2010));
        assertEquals(DISABLE, key.update(false, true, true, 2, 2020));
    }

    @Test
    void reconnectStartsWithAnInactiveKey() {
        assertEquals(ENABLE, key.update(false, true, true, 60, 0));
        key.reset();
        assertEquals(NONE, key.update(false, false, false, 60, 1));
        assertEquals(ENABLE, key.update(false, true, true, 60, 2));
    }
}
