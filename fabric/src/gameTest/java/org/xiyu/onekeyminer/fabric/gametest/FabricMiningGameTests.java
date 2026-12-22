package org.xiyu.onekeyminer.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

public final class FabricMiningGameTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void playerBreakTriggersChainOnlyWhileActive(GameTestHelper test) {
        PlayerBreakScenario.playerBreakTriggersChainOnlyWhileActive(test, test.makeMockServerPlayerInLevel());
    }
}
