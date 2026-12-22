package org.xiyu.onekeyminer.neoforge.gametest;

import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

@Mod("onekeyminer_tests")
public final class NeoForgeMiningGameTests {
    public NeoForgeMiningGameTests(IEventBus bus) {
        var functions = DeferredRegister.create(Registries.TEST_FUNCTION, "onekeyminer_tests");
        functions.register("active_break", () -> PlayerBreakScenario::playerBreakTriggersChainOnlyWhileActive);
        functions.register(bus);
    }
}
