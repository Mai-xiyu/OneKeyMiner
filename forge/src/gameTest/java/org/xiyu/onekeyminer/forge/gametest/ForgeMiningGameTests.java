package org.xiyu.onekeyminer.forge.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

@Mod("onekeyminer_tests")
public final class ForgeMiningGameTests {
    public ForgeMiningGameTests(FMLJavaModLoadingContext context) {
        var functions = DeferredRegister.create(Registries.TEST_FUNCTION, "onekeyminer_tests");
        functions.register("active_break", () -> PlayerBreakScenario::playerBreakTriggersChainOnlyWhileActive);
        functions.register(context.getModBusGroup());
    }
}
