package org.xiyu.onekeyminer.forge.gametest;

import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.UUID;
import javax.xml.parsers.ParserConfigurationException;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.xiyu.onekeyminer.gametest.PlayerBreakScenario;

@Mod("onekeyminer_tests")
@GameTestHolder("onekeyminer_tests")
@PrefixGameTestTemplate(false)
public final class ForgeMiningGameTests {
    public ForgeMiningGameTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
    }

    @GameTest(template = "arena")
    public static void activeBreak(GameTestHelper test) {
        // Forge's login hooks require a Netty channel that the vanilla mock lacks.
        var player = new FakePlayer(test.getLevel(), new GameProfile(UUID.randomUUID(), "test-miner"));
        PlayerBreakScenario.playerBreakTriggersChainOnlyWhileActive(test, player);
    }
}
