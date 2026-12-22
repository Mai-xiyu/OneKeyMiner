package org.xiyu.onekeyminer.forge.gametest;

import java.io.File;
import javax.xml.parsers.ParserConfigurationException;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.GameTestDontPrefix;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

@Mod("onekeyminer_tests")
@GameTestHolder(namespace = "onekeyminer_tests")
@GameTestDontPrefix
public final class ForgeMiningGameTests {
    public ForgeMiningGameTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
    }

    @GameTest(template = "arena")
    public static void activeBreak(GameTestHelper test) {
        PlayerBreakScenario.playerBreakTriggersChainOnlyWhileActive(test);
    }
}
