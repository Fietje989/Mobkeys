package de.mobkeys;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MobKeysClient implements ClientModInitializer {
	public static final String CATEGORY = "key.categories.mobkeys";

	private static final int[] DEFAULT_KEYS = {
		GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C,
		GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N
	};

	private static KeyBinding menuKey;
	private static final KeyBinding[] slotKeys = new KeyBinding[MobConfig.SLOT_COUNT];

	@Override
	public void onInitializeClient() {
		MobConfig.get();

		menuKey = KeyBindingHelper.registerKeyBinding(
			new KeyBinding("key.mobkeys.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));

		for (int i = 0; i < MobConfig.SLOT_COUNT; i++) {
			slotKeys[i] = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.mobkeys.slot." + (i + 1), InputUtil.Type.KEYSYM, DEFAULT_KEYS[i], CATEGORY));
		}

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) {
				return;
			}
			while (menuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new ConfigScreen());
				}
			}
			for (int i = 0; i < MobConfig.SLOT_COUNT; i++) {
				while (slotKeys[i].wasPressed()) {
					MobConfig.Slot slot = MobConfig.get().slots.get(i);
					Spawner.spawn(slot.mob, slot.count);
				}
			}
		});
	}
}
