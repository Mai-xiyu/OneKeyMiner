package org.xiyu.onekeyminer.legacy.fabric.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xiyu.onekeyminer.legacy.fabric.LegacyFabricMiner;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class LegacyInteractionMixin {
    @Shadow public ServerPlayerEntity player;
    @Shadow public World world;
    @Unique private boolean onekeyminer$executing;
    @Unique private LegacyFabricMiner.Action onekeyminer$break;
    @Unique private LegacyFabricMiner.Action onekeyminer$use;

    // Legacy Yarn build 604 leaves the public harvest and block-use methods unnamed.
    @Inject(method = "method_10766", at = @At("HEAD"))
    private void onekeyminer$beforeBreak(BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (!onekeyminer$executing) {
            onekeyminer$break = LegacyFabricMiner.capture(player, world, pos, Hand.MAIN_HAND, true);
        }
    }

    @Inject(method = "method_10766", at = @At("RETURN"))
    private void onekeyminer$afterBreak(BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (onekeyminer$executing) return;
        LegacyFabricMiner.Action action = onekeyminer$break;
        onekeyminer$break = null;
        if (action == null || !result.getReturnValueZ()) return;
        onekeyminer$executing = true;
        try {
            action.mine((ServerPlayerInteractionManager) (Object) this);
        } finally {
            onekeyminer$executing = false;
        }
    }

    @Inject(method = "method_12792", at = @At("HEAD"))
    private void onekeyminer$beforeUse(PlayerEntity user, World level, ItemStack stack, Hand hand, BlockPos pos,
                                       Direction side, float x, float y, float z, CallbackInfoReturnable<ActionResult> result) {
        if (!onekeyminer$executing) {
            onekeyminer$use = user == player ? LegacyFabricMiner.capture(player, level, pos, hand, false) : null;
        }
    }

    @Inject(method = "method_12792", at = @At("RETURN"))
    private void onekeyminer$afterUse(PlayerEntity user, World level, ItemStack stack, Hand hand, BlockPos pos,
                                      Direction side, float x, float y, float z, CallbackInfoReturnable<ActionResult> result) {
        if (onekeyminer$executing) return;
        LegacyFabricMiner.Action action = onekeyminer$use;
        onekeyminer$use = null;
        if (action == null || result.getReturnValue() != ActionResult.SUCCESS) return;
        onekeyminer$executing = true;
        try {
            action.interact((ServerPlayerInteractionManager) (Object) this, side, x, y, z);
        } finally {
            onekeyminer$executing = false;
        }
    }
}
