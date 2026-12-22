package org.xiyu.onekeyminer.legacy.fabric;

import net.minecraft.Bootstrap;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyFabricMinerTest {
    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.initialize();
    }

    @Test
    void preservesVariantWhileIgnoringLogAxisAndLeafDecay() {
        assertTrue(LegacyFabricMiner.matches(Blocks.LOG.stateFromData(0), Blocks.LOG.stateFromData(4)));
        assertFalse(LegacyFabricMiner.matches(Blocks.LOG.stateFromData(0), Blocks.LOG.stateFromData(1)));
        assertFalse(LegacyFabricMiner.matches(Blocks.LOG.stateFromData(0), Blocks.LOG2.stateFromData(0)));
        assertTrue(LegacyFabricMiner.matches(Blocks.LEAVES.stateFromData(1), Blocks.LEAVES.stateFromData(9)));
        assertFalse(LegacyFabricMiner.matches(Blocks.WOOL.stateFromData(0), Blocks.WOOL.stateFromData(14)));
    }

    @Test
    void loadsTheRequiredInteractionMixins() throws ClassNotFoundException {
        // Both injections are required, so a mapping or signature mismatch fails class loading.
        Class.forName(ServerPlayerInteractionManager.class.getName());
    }

    @Test
    void requiresTheVanillaToolTransition() {
        assertTrue(LegacyFabricMiner.transformed(Items.IRON_HOE, Blocks.DIRT.stateFromData(1), Blocks.DIRT.stateFromData(0)));
        assertTrue(LegacyFabricMiner.transformed(Items.IRON_HOE, Blocks.GRASS_PATH.getDefaultState(), Blocks.FARMLAND.getDefaultState()));
        assertTrue(LegacyFabricMiner.transformed(Items.IRON_SHOVEL, Blocks.GRASS.getDefaultState(), Blocks.GRASS_PATH.getDefaultState()));
        assertFalse(LegacyFabricMiner.transformed(Items.IRON_HOE, Blocks.DIRT.stateFromData(0), Blocks.DIRT.stateFromData(0)));
        assertFalse(LegacyFabricMiner.transformed(Items.IRON_HOE, Blocks.DIRT.stateFromData(2), Blocks.FARMLAND.getDefaultState()));
        assertFalse(LegacyFabricMiner.transformed(Items.IRON_SHOVEL, Blocks.DIRT.stateFromData(0), Blocks.GRASS_PATH.getDefaultState()));
        assertTrue(LegacyFabricMiner.matches(Blocks.FARMLAND.stateFromData(0), Blocks.FARMLAND.stateFromData(7)));
    }

    @Test
    void requiresTheActualCropForTheSeed() {
        assertTrue(LegacyFabricMiner.planted(Items.CARROT, Blocks.CARROTS));
        assertTrue(LegacyFabricMiner.planted(Items.NETHER_WART, Blocks.NETHER_WART));
        assertFalse(LegacyFabricMiner.planted(Items.WHEAT_SEEDS, Blocks.CARROTS));
        assertFalse(LegacyFabricMiner.planted(Items.WHEAT_SEEDS, Blocks.AIR));
        assertFalse(LegacyFabricMiner.planted(Items.STICK, Blocks.WHEAT));
    }

    @Test
    void missingReleasedAndExpiredKeysCannotAuthorizeAnAction() {
        assertFalse(LegacyFabricMiner.active(null, 50));
        assertTrue(LegacyFabricMiner.active(50, 149));
        assertFalse(LegacyFabricMiner.active(50, 150));
        assertFalse(LegacyFabricMiner.active(50, 0));
    }
}
