package org.xiyu.onekeyminer.legacy.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.legacyfabric.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.legacyfabric.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.legacyfabric.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.legacyfabric.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.legacyfabric.fabric.api.client.rendering.v1.HudRenderCallback;
import net.legacyfabric.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.xiyu.onekeyminer.api.OneKeyMinerAPI;
import org.xiyu.onekeyminer.api.OneKeyMinerAPI.PreviewHudSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LegacyFabricClient implements ClientModInitializer {
    private static KeyBinding activation;
    private static boolean sentActive;
    private static int ticks;
    private static int previewLimit;
    private static int previewDistance;
    private static boolean previewDiagonal;

    @Override
    public void onInitializeClient() {
        activation = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.onekeyminer.hold",
                Keyboard.KEY_GRAVE, "category.onekeyminer"));
        KeyBinding settingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.onekeyminer.config",
                Keyboard.KEY_K, "category.onekeyminer"));
        ClientPlayNetworking.registerGlobalReceiver(LegacyFabricMiner.POLICY_CHANNEL, (client, handler, buffer, responseSender) -> {
            if (buffer.readableBytes() != 9) return;
            int limit = buffer.readInt();
            int distance = buffer.readInt();
            boolean diagonal = buffer.readBoolean();
            if (limit < 0 || limit > 10240 || distance < 1 || distance > 128) return;
            client.submit(() -> {
                if (client.getNetworkHandler() != handler) return;
                previewLimit = limit;
                previewDistance = distance;
                previewDiagonal = diagonal;
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            previewLimit = 0;
            sentActive = false;
            OneKeyMinerAPI.updatePreview(Collections.emptyList());
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ticks++;
            if (settingsKey.wasPressed() && client.currentScreen == null) client.setScreen(new LegacyHudScreen());
            boolean active = previewLimit > 0 && client.player != null && client.world != null
                    && client.currentScreen == null && activation.isPressed();
            if (ClientPlayNetworking.canSend(LegacyFabricMiner.KEY_CHANNEL) && (active != sentActive || active && ticks % 40 == 0)) {
                PacketByteBuf buffer = PacketByteBufs.create();
                buffer.writeBoolean(active);
                ClientPlayNetworking.send(LegacyFabricMiner.KEY_CHANNEL, buffer);
                sentActive = active;
            }
            if (!active || client.result == null || client.result.type != BlockHitResult.Type.BLOCK) {
                OneKeyMinerAPI.updatePreview(Collections.emptyList());
            } else if (ticks % 4 == 0) {
                BlockPos origin = client.result.getBlockPos();
                if (client.world.isAir(origin)) {
                    OneKeyMinerAPI.updatePreview(Collections.emptyList());
                } else {
                    OneKeyMinerAPI.updatePreview(LegacyFabricMiner.targets(client.world, origin,
                            client.world.getBlockState(origin), previewLimit, previewDistance, previewDiagonal, false));
                }
            }
        });
        HudRenderCallback.EVENT.register((client, tickDelta) -> render(client));
    }

    private static void render(MinecraftClient client) {
        PreviewHudSettings settings = OneKeyMinerAPI.getPreviewHudSettings();
        if (!settings.enabled() || client.options.hudHidden || OneKeyMinerAPI.getPreviewBlocks().isEmpty()) return;
        List<String> lines = new ArrayList<>();
        lines.add(I18n.translate("onekeyminer.hud.preview_title"));
        if (settings.showShape()) lines.add(I18n.translate("onekeyminer.hud.shape", I18n.translate("onekeyminer.shape.amorphous")));
        if (settings.showCount()) lines.add(I18n.translate("onekeyminer.hud.count", OneKeyMinerAPI.getPreviewBlocks().size()));
        if (settings.showMax()) lines.add(I18n.translate("onekeyminer.hud.max", previewLimit));
        if (lines.size() == 1) return;
        int width = 0;
        for (String line : lines) width = Math.max(width, client.textRenderer.getStringWidth(line));
        width += 10;
        int height = lines.size() * 12 + 6;
        Window window = new Window(client);
        int screenWidth = window.getWidth();
        int screenHeight = window.getHeight();
        float scale = Math.min(settings.scale(), Math.min(screenWidth / (float) (width + 4), screenHeight / (float) (height + 2)));
        int left = Math.max(2, Math.min(settings.x(), (int) (screenWidth - (width + 2) * scale)));
        int top = Math.max(2, Math.min(settings.y(), (int) (screenHeight - height * scale)));
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(left, top, 0);
            GL11.glScalef(scale, scale, 1);
            if (settings.backgroundAlpha() > 0) DrawableHelper.fill(-2, -2, width + 2, height, settings.backgroundAlpha() << 24);
            for (int index = 0; index < lines.size(); index++) {
                client.textRenderer.drawWithShadow(lines.get(index), 0, index * 12, index == 0 ? 0xFF55FFFF : 0xFFFFFFFF);
            }
        } finally {
            GL11.glPopMatrix();
        }
    }
}
