package org.xiyu.onekeyminer.forge.gametest.mixin;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraftforge.gametest.GameTestMain;
import net.minecraftforge.server.loading.ServerModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Forge 55 still delegates to the dedicated server after Mojang split off the GameTest main.
@Mixin(value = GameTestMain.class, remap = false)
abstract class GameTestMainMixin {
    @Redirect(method = "main", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/Main;main([Ljava/lang/String;)V"))
    private static void runGameTests(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ServerModLoader.load();
        net.minecraft.gametest.Main.main(args);
    }
}
