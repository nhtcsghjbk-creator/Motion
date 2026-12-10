package dev.snapshift;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Snapshift implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("snapshift", "controls"));
    private static final KeyBinding OPEN_STUDIO = KeyBindingHelper.registerKeyBinding(new KeyBinding(
        "key.snapshift.open_studio", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY));

    @Override public void onInitializeClient() {
        Settings.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_STUDIO.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new StudioScreen(null));
            }
        });
    }
}
