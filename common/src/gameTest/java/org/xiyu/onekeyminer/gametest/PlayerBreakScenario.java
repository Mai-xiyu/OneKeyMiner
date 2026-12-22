package org.xiyu.onekeyminer.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.xiyu.onekeyminer.mining.MiningStateManager;

public final class PlayerBreakScenario {
    public static void playerBreakTriggersChainOnlyWhileActive(GameTestHelper test) {
        var player = test.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        var origin = new BlockPos(2, 2, 2);
        var neighbor = origin.east();
        var isolated = origin.east(3);
        test.setBlock(origin, Blocks.IRON_ORE);
        test.setBlock(neighbor, Blocks.IRON_ORE);
        test.setBlock(isolated, Blocks.IRON_ORE);
        test.assertTrue(player.gameMode.destroyBlock(test.absolutePos(origin)), Component.literal("vanilla break failed"));
        // Let deferred break handlers finish before checking the inactive case.
        test.runAfterDelay(2, () -> {
            test.assertBlockPresent(Blocks.IRON_ORE, neighbor);
            test.setBlock(origin, Blocks.IRON_ORE);
            MiningStateManager.setHoldingKey(player, true);
            try {
                test.assertTrue(player.gameMode.destroyBlock(test.absolutePos(origin)), Component.literal("active break failed"));
            } finally {
                MiningStateManager.setHoldingKey(player, false);
            }
            test.succeedWhen(() -> {
                test.assertBlockPresent(Blocks.AIR, origin);
                test.assertBlockPresent(Blocks.AIR, neighbor);
                test.assertBlockPresent(Blocks.IRON_ORE, isolated);
            });
        });
    }
}
