package org.xiyu.onekeyminer.legacy.fabric;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.xiyu.onekeyminer.api.OneKeyMinerAPI;
import org.xiyu.onekeyminer.api.OneKeyMinerAPI.PreviewHudSettings;

public final class LegacyHudScreen extends Screen {
    private PreviewHudSettings draft = OneKeyMinerAPI.getPreviewHudSettings();

    @Override
    public void init() {
        buttons.clear();
        int buttonWidth = Math.min(200, (width - 30) / 2);
        String[] keys = {"enabled", "shape", "count", "max", "x", "y", "scale", "alpha"};
        Object[] values = {draft.enabled(), draft.showShape(), draft.showCount(), draft.showMax(),
                draft.x(), draft.y(), Math.round(draft.scale() * 100) + "%", draft.backgroundAlpha()};
        for (int index = 0; index < keys.length; index++) {
            addButton(new ButtonWidget(index, width / 2 + (index % 2 == 0 ? -buttonWidth - 5 : 5),
                    40 + index / 2 * 24, buttonWidth, 20,
                    I18n.translate("config.onekeyminer.option.preview_hud_" + keys[index]) + ": " + values[index]));
        }
        addButton(new ButtonWidget(8, width / 2 - buttonWidth - 5, 136, buttonWidth * 2 + 10, 20,
                I18n.translate("config.onekeyminer.option.preview_hud_reset")));
        addButton(new ButtonWidget(9, width / 2 - buttonWidth - 5, height - 30, buttonWidth, 20, I18n.translate("gui.done")));
        addButton(new ButtonWidget(10, width / 2 + 5, height - 30, buttonWidth, 20, I18n.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        int option = button.id;
        if (option == 10) { client.setScreen(null); return; }
        if (option == 9) { OneKeyMinerAPI.setPreviewHudSettings(draft); client.setScreen(null); return; }
        if (option == 8) {
            draft = PreviewHudSettings.defaults();
        } else {
            draft = new PreviewHudSettings(option == 0 ? !draft.enabled() : draft.enabled(),
                    option == 4 ? (draft.x() >= width - 16 ? 0 : draft.x() + 8) : draft.x(),
                    option == 5 ? (draft.y() >= height - 16 ? 0 : draft.y() + 8) : draft.y(),
                    option == 6 ? (draft.scale() >= 2 ? 0.5f : draft.scale() + 0.25f) : draft.scale(),
                    option == 7 ? (draft.backgroundAlpha() >= 255 ? 0 : Math.min(255, draft.backgroundAlpha() + 32)) : draft.backgroundAlpha(),
                    option == 1 ? !draft.showShape() : draft.showShape(), option == 2 ? !draft.showCount() : draft.showCount(),
                    option == 3 ? !draft.showMax() : draft.showMax());
        }
        init();
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        renderBackground();
        drawCenteredString(textRenderer, I18n.translate("onekeyminer.hud.preview_title"), width / 2, 12, 0xFFFFFF);
        super.render(mouseX, mouseY, partialTicks);
    }
}
