package org.xiyu.onekeyminer.neoforge.gametest;

import java.io.File;
import javax.xml.parsers.ParserConfigurationException;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

@Mod("onekeyminer_tests")
@GameTestHolder("onekeyminer_tests")
@PrefixGameTestTemplate(false)
public final class NeoForgeMiningGameTests {
    public NeoForgeMiningGameTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
    }

    @GameTest(template = "arena")
    public static void activeBreak(GameTestHelper test) {
        PlayerBreakScenario.playerBreakTriggersChainOnlyWhileActive(test);
    }
}
