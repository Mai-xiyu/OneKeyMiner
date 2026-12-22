package org.xiyu.yee.onekeyminer.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import org.xiyu.onekeyminer.legacy.core.LegacyChainKey;
import org.xiyu.yee.onekeyminer.Onekeyminer;
import org.xiyu.yee.onekeyminer.api.ChainPositionStore;
import org.xiyu.yee.onekeyminer.config.ClientConfig;
import org.xiyu.yee.onekeyminer.network.ChainModePacket;
import org.xiyu.yee.onekeyminer.network.NetworkHandler;

@Mod.EventBusSubscriber(modid = Onekeyminer.MODID, value = Dist.CLIENT)
public class KeyBindings {
    // 连锁模式按键绑定
    public static final KeyMapping CHAIN_KEY = new KeyMapping(
            "key.onekeyminer.chain",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_GRAVE_ACCENT,
            "key.categories.onekeyminer"
    );

    private static final LegacyChainKey MODE = new LegacyChainKey();
    private static Object connection;
    private static String playerId;

    public static void registerKeyMappings(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(CHAIN_KEY);
    }

    public static void registerClientTick() {
        ClientRegistry.registerKeyBinding(HudConfigScreen.KEY);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        handleTimerTick();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) handleTimerTick();
    }

    public static void handleTimerTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (connection != minecraft.getConnection()) {
            if (playerId != null) ChainPositionStore.clearAll(playerId);
            connection = minecraft.getConnection();
            playerId = null;
            MODE.reset();
        }
        boolean openSettings = HudConfigScreen.KEY.consumeClick();
        boolean clicked = CHAIN_KEY.consumeClick();
        if (connection == null || minecraft.player == null) return;
        if (playerId == null) playerId = minecraft.player.getUUID().toString();
        if (openSettings && minecraft.screen == null) {
            minecraft.setScreen(new HudConfigScreen(null));
        }
        boolean inGame = minecraft.screen == null;
        boolean hold = ClientConfig.INSTANCE.requireKeyHold.get();
        LegacyChainKey.Change change = MODE.update(hold, inGame && clicked, inGame && CHAIN_KEY.isDown(),
                ClientConfig.INSTANCE.frozentimer.get(), System.nanoTime() / 1_000_000L);
        if (change == LegacyChainKey.Change.NONE) return;
        boolean active = change != LegacyChainKey.Change.DISABLE;
        NetworkHandler.sendToServer(new ChainModePacket(active));
        if (!hold) {
            ClientUtils.showStatusMessage(active ? "message.onekeyminer.mode_enabled" : "message.onekeyminer.mode_disabled");
        }
    }
}
