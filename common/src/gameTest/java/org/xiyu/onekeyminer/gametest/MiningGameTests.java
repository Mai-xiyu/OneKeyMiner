package org.xiyu.onekeyminer.gametest;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestRegistry;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.block.Blocks;
import org.xiyu.onekeyminer.shape.ShapeContext;
import org.xiyu.onekeyminer.shape.builtin.AmorphousShape;

/** Runs the shared target-selection code in the vanilla dedicated GameTest server. */
public final class MiningGameTests {
    private static final BlockPos ORIGIN = new BlockPos(1, 1, 1);

    public static void main(String[] args) throws Exception {
        // In this version MinecraftServer only advances the GameTest ticker in development mode.
        SharedConstants.IS_RUNNING_IN_IDE = true;
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        GameTestRegistry.register(MiningGameTests.class);
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
        var storage = LevelStorageSource.createDefault(Path.of(".")).createAccess("world");
        var packs = ServerPacksSource.createPackRepository(storage);
        var tests = GameTestRegistry.getAllTestFunctions();
        MinecraftServer.spin(thread -> GameTestServer.create(thread, storage, packs,
                GameTestRunner.groupTestsIntoBatches(tests), new BlockPos(0, 60, 0)));
    }

    private static List<BlockPos> targets(GameTestHelper test, int count, int distance, boolean diagonals) {
        return new AmorphousShape().collectBlocks(new ShapeContext.Builder()
                .level(test.getLevel()).originPos(test.absolutePos(ORIGIN))
                .originState(Blocks.IRON_ORE.defaultBlockState()).allowDiagonal(diagonals)
                .maxBlocks(count).maxDistance(distance).build());
    }

    @GameTest(template = "arena")
    public void connectedVein(GameTestHelper test) {
        test.setBlock(ORIGIN, Blocks.IRON_ORE);
        test.setBlock(ORIGIN.east(), Blocks.IRON_ORE);
        test.setBlock(ORIGIN.east(2), Blocks.STONE);
        test.setBlock(ORIGIN.east(3), Blocks.IRON_ORE);
        var expected = List.of(test.absolutePos(ORIGIN.east()));
        test.assertTrue(targets(test, 64, 16, false).equals(expected), "only the connected neighbor is a derived target");
        test.setBlock(ORIGIN, Blocks.AIR);
        test.assertTrue(targets(test, 64, 16, false).equals(expected), "selection after vanilla breaks the origin");
        test.succeed();
    }

    @GameTest(template = "arena")
    public void targetLimits(GameTestHelper test) {
        for (int i = 0; i <= 4; i++) test.setBlock(ORIGIN.east(i), Blocks.IRON_ORE);
        var first = test.absolutePos(ORIGIN.east());
        var second = test.absolutePos(ORIGIN.east(2));
        test.assertTrue(targets(test, 1, 16, false).equals(List.of(first)), "derived block limit");
        test.assertTrue(targets(test, 64, 2, false).equals(List.of(first, second)), "distance limit");
        test.succeed();
    }

    @GameTest(template = "arena")
    public void diagonalConnection(GameTestHelper test) {
        var neighbor = ORIGIN.east().above();
        test.setBlock(ORIGIN, Blocks.IRON_ORE);
        test.setBlock(neighbor, Blocks.IRON_ORE);
        test.assertTrue(targets(test, 64, 16, false).isEmpty(), "face-only search crossed a corner");
        test.assertTrue(targets(test, 64, 16, true).equals(List.of(test.absolutePos(neighbor))), "diagonal neighbor");
        test.succeed();
    }
}
