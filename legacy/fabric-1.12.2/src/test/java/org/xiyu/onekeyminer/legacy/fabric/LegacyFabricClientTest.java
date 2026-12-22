package org.xiyu.onekeyminer.legacy.fabric;

import net.legacyfabric.fabric.impl.client.keybinding.KeyBindingRegistryImpl;
import net.minecraft.client.option.KeyBinding;
import org.junit.jupiter.api.Test;
import org.lwjgl.input.Keyboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyFabricClientTest {
    @Test
    void registersTwoSortableKeysAndRespectsRebinding() {
        new LegacyFabricClient().onInitializeClient();
        KeyBinding jump = new KeyBinding("key.jump", Keyboard.KEY_SPACE, "key.categories.movement");
        // Exercise the same registry merge as game options, without opening a display.
        KeyBinding[] all = KeyBindingRegistryImpl.process(new KeyBinding[] {jump});
        assertEquals(3, all.length);
        KeyBinding hold = null;
        KeyBinding settings = null;
        for (KeyBinding key : all) {
            if ("key.onekeyminer.hold".equals(key.getTranslationKey())) hold = key;
            if ("key.onekeyminer.config".equals(key.getTranslationKey())) settings = key;
        }
        assertNotNull(hold);
        assertNotNull(settings);
        assertEquals(Keyboard.KEY_GRAVE, hold.getCode());
        assertEquals(Keyboard.KEY_K, settings.getCode());
        assertNotEquals(0, hold.compareTo(jump));
        hold.setCode(Keyboard.KEY_H);
        KeyBinding.updateKeysByCode();
        KeyBinding.setKeyPressed(Keyboard.KEY_H, true);
        assertTrue(hold.isPressed());
        assertFalse(settings.isPressed());
        KeyBinding.setKeyPressed(Keyboard.KEY_H, false);
        assertFalse(hold.isPressed());
    }
}
