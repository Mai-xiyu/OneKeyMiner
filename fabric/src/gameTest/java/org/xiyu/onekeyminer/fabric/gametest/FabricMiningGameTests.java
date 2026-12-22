package org.xiyu.onekeyminer.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

public final class FabricMiningGameTests {
    @GameTest
    public void playerBreakTriggersChainOnlyWhileActive(GameTestHelper test) {
        PlayerBreakScenario.playerBreakTriggersChainOnlyWhileActive(test);
    }
}
