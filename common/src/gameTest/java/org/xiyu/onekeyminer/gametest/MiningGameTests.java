package org.xiyu.onekeyminer.gametest;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestMainUtil;
import net.minecraft.gametest.framework.TestFunctionLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import org.xiyu.onekeyminer.shape.ShapeContext;
import org.xiyu.onekeyminer.shape.builtin.AmorphousShape;

/** Runs the shared target-selection code in the vanilla dedicated GameTest server. */
public final class MiningGameTests extends TestFunctionLoader {
    private static final BlockPos ORIGIN = new BlockPos(1, 1, 1);

    public static void main(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        TestFunctionLoader.registerLoader(new MiningGameTests());
        GameTestMainUtil.runGameTestServer(args, ignored -> {});
    }

    @Override
    public void load(BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> register) {
        register.accept(key("connected_vein"), MiningGameTests::connectedVein);
        register.accept(key("target_limits"), MiningGameTests::targetLimits);
        register.accept(key("diagonal_connection"), MiningGameTests::diagonalConnection);
    }

    private static ResourceKey<Consumer<GameTestHelper>> key(String path) {
        return ResourceKey.create(Registries.TEST_FUNCTION, ResourceLocation.fromNamespaceAndPath("onekeyminer", path));
    }

    private static List<BlockPos> targets(GameTestHelper test, int count, int distance, boolean diagonals) {
        return new AmorphousShape().collectBlocks(new ShapeContext.Builder()
                .level(test.getLevel()).originPos(test.absolutePos(ORIGIN))
                .originState(Blocks.IRON_ORE.defaultBlockState()).allowDiagonal(diagonals)
                .maxBlocks(count).maxDistance(distance).build());
    }

    private static void connectedVein(GameTestHelper test) {
        test.setBlock(ORIGIN, Blocks.IRON_ORE);
        test.setBlock(ORIGIN.east(), Blocks.IRON_ORE);
        test.setBlock(ORIGIN.east(2), Blocks.STONE);
        test.setBlock(ORIGIN.east(3), Blocks.IRON_ORE);
        var expected = List.of(test.absolutePos(ORIGIN.east()));
        test.assertValueEqual(targets(test, 64, 16, false), expected, Component.literal("only the connected neighbor is a derived target"));
        test.setBlock(ORIGIN, Blocks.AIR);
        test.assertValueEqual(targets(test, 64, 16, false), expected, Component.literal("selection after vanilla breaks the origin"));
        test.succeed();
    }

    private static void targetLimits(GameTestHelper test) {
        for (int i = 0; i <= 4; i++) test.setBlock(ORIGIN.east(i), Blocks.IRON_ORE);
        var first = test.absolutePos(ORIGIN.east());
        var second = test.absolutePos(ORIGIN.east(2));
        test.assertValueEqual(targets(test, 1, 16, false), List.of(first), Component.literal("derived block limit"));
        test.assertValueEqual(targets(test, 64, 2, false), List.of(first, second), Component.literal("distance limit"));
        test.succeed();
    }

    private static void diagonalConnection(GameTestHelper test) {
        var neighbor = ORIGIN.east().above();
        test.setBlock(ORIGIN, Blocks.IRON_ORE);
        test.setBlock(neighbor, Blocks.IRON_ORE);
        test.assertTrue(targets(test, 64, 16, false).isEmpty(), Component.literal("face-only search crossed a corner"));
        test.assertValueEqual(targets(test, 64, 16, true), List.of(test.absolutePos(neighbor)), Component.literal("diagonal neighbor"));
        test.succeed();
    }
}
