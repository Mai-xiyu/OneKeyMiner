package org.xiyu.onekeyminer.legacy.fabric;

import net.fabricmc.api.ModInitializer;
import net.legacyfabric.fabric.api.networking.v1.PacketByteBufs;
import net.legacyfabric.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.legacyfabric.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShovelItem;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.Hand;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.xiyu.onekeyminer.legacy.core.LegacyChainSearch;
import org.xiyu.onekeyminer.legacy.core.LegacyPosition;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class LegacyFabricMiner implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger("OneKeyMiner");
    // 1.12.2 reads at most 20 characters in a client custom payload channel.
    static final String KEY_CHANNEL = "okm:key_v1";
    static final String POLICY_CHANNEL = "okm:policy_v1";
    private static final Map<ServerPlayNetworkHandler, Integer> HELD = new IdentityHashMap<>();

    @Override
    public void onInitialize() {
        LegacyFabricConfig.load();
        ServerPlayNetworking.registerGlobalReceiver(KEY_CHANNEL, (server, player, handler, buffer, sender) -> {
            if (buffer.readableBytes() != 1) return;
            int value = buffer.readUnsignedByte();
            if (value > 1) return;
            server.submit(() -> {
                if (server.getPlayerManager().getPlayer(player.getUuid()) != player) return;
                if (value == 1) HELD.put(handler, server.getTicks());
                else HELD.remove(handler);
            });
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            LegacyFabricConfig config = LegacyFabricConfig.get();
            PacketByteBuf policy = PacketByteBufs.create();
            policy.writeInt(config.enabled ? config.maxBlocks : 0);
            policy.writeInt(config.maxDistance);
            policy.writeBoolean(config.allowDiagonal);
            ServerPlayNetworking.send(handler.player, POLICY_CHANNEL, policy);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HELD.remove(handler));
    }

    static boolean matches(BlockState origin, BlockState candidate) {
        Block block = origin.getBlock();
        if (block != candidate.getBlock()) return false;
        // The low two bits encode species. Ignore log axis and leaf decay flags.
        if (block instanceof LogBlock || block instanceof LeavesBlock) {
            return (block.getData(origin) & 3) == (block.getData(candidate) & 3);
        }
        // Farmland moisture does not change what can be planted on it.
        return block == Blocks.FARMLAND || origin.equals(candidate);
    }

    static List<BlockPos> targets(World world, BlockPos origin, BlockState original,
                                  int limit, int distance, boolean diagonal, boolean horizontal) {
        List<LegacyPosition> positions = LegacyChainSearch.findConnected(
                new LegacyPosition(origin.getX(), origin.getY(), origin.getZ()), limit, distance, diagonal,
                candidate -> {
                    if (horizontal && candidate.getY() != origin.getY()) return false;
                    BlockPos pos = new BlockPos(candidate.getX(), candidate.getY(), candidate.getZ());
                    // The originating action has already changed this block on the server.
                    return origin.equals(pos) || world.isLoaded(pos, false) && world.getWorldBorder().contains(pos)
                            && matches(original, world.getBlockState(pos));
                });
        List<BlockPos> result = new ArrayList<>(positions.size());
        for (LegacyPosition pos : positions) result.add(new BlockPos(pos.getX(), pos.getY(), pos.getZ()));
        return result;
    }

    static boolean active(Integer lastTick, int tick) {
        return lastTick != null && tick - lastTick >= 0 && tick - lastTick < 100;
    }

    private static boolean canModify(ServerPlayerEntity player, World world, BlockPos pos) {
        return player.world == world && world.isLoaded(pos, false) && world.getWorldBorder().contains(pos)
                && world.canPlayerModifyAt(player, pos);
    }

    public static Action capture(ServerPlayerEntity player, World world, BlockPos origin, Hand hand, boolean mining) {
        LegacyFabricConfig config = LegacyFabricConfig.get();
        if (!config.enabled || player.isSpectator() || !active(HELD.get(player.networkHandler), world.getServer().getTicks())
                || !canModify(player, world, origin) || world.isAir(origin)) return null;
        BlockState state = world.getBlockState(origin);
        if (config.blacklist.contains(Block.REGISTRY.getIdentifier(state.getBlock()).toString())) return null;
        ItemStack stack = player.getStackInHand(hand);
        if (mining) {
            if (!config.allowBareHand && stack.isEmpty()) return null;
        } else if (stack.isEmpty() || !config.enableInteraction && !config.enablePlanting) {
            return null;
        }
        return new Action(player, world, origin, state, hand, stack.copy(), !mining && world.isAir(origin.up()));
    }

    static boolean transformed(Item item, BlockState before, BlockState after) {
        Block source = before.getBlock();
        if (item instanceof ShovelItem) {
            return source == Blocks.GRASS && after.getBlock() == Blocks.GRASS_PATH;
        }
        if (!(item instanceof HoeItem)) return false;
        if (source == Blocks.DIRT && before.get(DirtBlock.VARIANT) == DirtBlock.DirtType.COARSE_DIRT) {
            return after.getBlock() == Blocks.DIRT && after.get(DirtBlock.VARIANT) == DirtBlock.DirtType.DIRT;
        }
        return after.getBlock() == Blocks.FARMLAND && (source == Blocks.GRASS || source == Blocks.GRASS_PATH
                || source == Blocks.DIRT && before.get(DirtBlock.VARIANT) == DirtBlock.DirtType.DIRT);
    }

    static boolean planted(Item item, Block crop) {
        return item == Items.WHEAT_SEEDS && crop == Blocks.WHEAT
                || item == Items.POTATO && crop == Blocks.POTATOES
                || item == Items.CARROT && crop == Blocks.CARROTS
                || item == Items.BEETROOT_SEED && crop == Blocks.BEETROOTS
                || item == Items.PUMPKIN_SEEDS && crop == Blocks.PUMPKIN_STEM
                || item == Items.MELON_SEEDS && crop == Blocks.MELON_STEM
                || item == Items.NETHER_WART && crop == Blocks.NETHER_WART;
    }

    public static final class Action {
        private final ServerPlayerEntity player;
        private final World world;
        private final BlockPos origin;
        private final BlockState state;
        private final Hand hand;
        private final ItemStack tool;
        private final boolean emptyAbove;

        private Action(ServerPlayerEntity player, World world, BlockPos origin, BlockState state,
                       Hand hand, ItemStack tool, boolean emptyAbove) {
            this.player = player;
            this.world = world;
            this.origin = origin;
            this.state = state;
            this.hand = hand;
            this.tool = tool;
            this.emptyAbove = emptyAbove;
        }

        private boolean canContinue(LegacyFabricConfig config) {
            ItemStack current = player.getStackInHand(hand);
            if (player.world != world || player.isSpectator() || current.isEmpty() != tool.isEmpty()
                    || !current.isEmpty() && tool.getItem() != current.getItem()) return false;
            return player.isCreative() || (!config.consumeHunger || player.getHungerManager().getFoodLevel() > config.minHungerLevel)
                    && (!current.isDamageable() || current.getMaxDamage() - current.getDamage() > config.preserveDurability);
        }

        public void mine(ServerPlayerInteractionManager manager) {
            if (matches(state, world.getBlockState(origin))) return;
            LegacyFabricConfig config = LegacyFabricConfig.get();
            for (BlockPos pos : targets(world, origin, state, config.maxBlocks, config.maxDistance, config.allowDiagonal, false)) {
                if (pos.equals(origin)) continue;
                if (!canContinue(config)) break;
                if (!canModify(player, world, pos)) continue;
                BlockState target = world.getBlockState(pos);
                if (!matches(state, target) || !player.isCreative() && target.getBlock().getHardness(target, world, pos) < 0) continue;
                // The public player break path handles harvesting, durability and drops.
                if (manager.method_10766(pos) && !player.isCreative() && config.consumeHunger) {
                    player.addExhaustion(0.025f);
                }
            }
        }

        public void interact(ServerPlayerInteractionManager manager, Direction side, float x, float y, float z) {
            LegacyFabricConfig config = LegacyFabricConfig.get();
            BlockState after = world.getBlockState(origin);
            Item item = tool.getItem();
            boolean planting = config.enablePlanting && side == Direction.UP && emptyAbove && matches(state, after)
                    && (after.getBlock() == Blocks.FARMLAND || after.getBlock() == Blocks.SOULSAND)
                    && planted(item, world.getBlockState(origin.up()).getBlock());
            if (!planting && !(config.enableInteraction && transformed(item, state, after))) return;
            for (BlockPos pos : targets(world, origin, state, config.maxBlocks, config.maxDistance, false, true)) {
                if (pos.equals(origin)) continue;
                if (!canContinue(config)) break;
                if (!canModify(player, world, pos) || !matches(state, world.getBlockState(pos))
                        || !world.isAir(pos.up()) || planting && !canModify(player, world, pos.up())) continue;
                manager.method_12792(player, world, player.getStackInHand(hand), hand, pos, side, x, y, z);
            }
        }
    }
}
