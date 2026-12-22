package org.xiyu.yee.onekeyminer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.xiyu.onekeyminer.legacy.core.LegacyChainKey;
import org.xiyu.yee.onekeyminer.Onekeyminer;
import org.xiyu.yee.onekeyminer.api.ChainPositionStore;
import org.xiyu.yee.onekeyminer.config.ClientConfig;
import org.xiyu.yee.onekeyminer.network.ChainModePacket;
import org.xiyu.yee.onekeyminer.network.NetworkHandler;

@Mod.EventBusSubscriber(modid = Onekeyminer.MODID, value = Side.CLIENT)
public class KeyBindings {
    // 连锁模式按键绑定
    public static final KeyBinding CHAIN_KEY = new KeyBinding(
            "key.onekeyminer.chain",
            KeyConflictContext.IN_GAME, // ★ 关键修复
            org.lwjgl.input.Keyboard.KEY_GRAVE,
            "key.categories.onekeyminer"
        );

    private static final LegacyChainKey MODE = new LegacyChainKey();
    private static Object connection;
    private static String playerId;

    public static void registerKeyMappings() {
        ClientRegistry.registerKeyBinding(CHAIN_KEY);
    }

    public static void registerClientTick() {
        ClientRegistry.registerKeyBinding(HudConfigScreen.KEY);
    }

    @SubscribeEvent
    public static void onKeyInput(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) handleTimerTick();
    }

    public static void handleTimerTick() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (connection != minecraft.getConnection()) {
            if (playerId != null) ChainPositionStore.clearAll(playerId);
            connection = minecraft.getConnection();
            playerId = null;
            MODE.reset();
        }
        boolean openSettings = HudConfigScreen.KEY.isPressed();
        boolean clicked = CHAIN_KEY.isPressed();
        if (connection == null || minecraft.player == null) return;
        if (playerId == null) playerId = minecraft.player.getUniqueID().toString();
        if (openSettings && minecraft.currentScreen == null) {
            minecraft.displayGuiScreen(new HudConfigScreen(null));
        }
        boolean inGame = minecraft.currentScreen == null;
        boolean hold = ClientConfig.INSTANCE.requireKeyHold.get();
        LegacyChainKey.Change change = MODE.update(hold, inGame && clicked, inGame && CHAIN_KEY.isKeyDown(),
                ClientConfig.INSTANCE.frozentimer.get(), System.nanoTime() / 1_000_000L);
        if (change == LegacyChainKey.Change.NONE) return;
        boolean active = change != LegacyChainKey.Change.DISABLE;
        NetworkHandler.sendToServer(new ChainModePacket(active));
        if (!hold) {
            ClientUtils.showStatusMessage(active ? "message.onekeyminer.mode_enabled" : "message.onekeyminer.mode_disabled");
        }
    }
}
