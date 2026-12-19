package com.smoothcraft.client;

import com.smoothcraft.client.gui.SmoothCraftConfigScreen;
import com.smoothcraft.config.SmoothCraftConfig;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * 快捷键：
 *   F7 —— 热重载配置文件（手工改 JSON 之后用）
 *   F8 —— 开关性能面板
 *   F9 —— 开关整个模组（排查兼容性时一键关掉所有优化）
 */
public final class SmoothCraftKeys {
	private static KeyBinding openConfig;
	private static KeyBinding toggleHud;
	private static KeyBinding toggleMod;
	private static KeyBinding reloadConfig;

	private SmoothCraftKeys() {
	}

	public static void register() {
		openConfig = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.smoothcraft.open_config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, KeyBinding.Category.MISC));
		toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.smoothcraft.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, KeyBinding.Category.MISC));
		toggleMod = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.smoothcraft.toggle_mod", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F9, KeyBinding.Category.MISC));
		reloadConfig = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.smoothcraft.reload_config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F7, KeyBinding.Category.MISC));
	}

	public static void handleInput() {
		if (toggleHud == null) {
			return;
		}

		boolean changed = false;

		while (openConfig.wasPressed()) {
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.currentScreen == null) {
				mc.setScreen(new SmoothCraftConfigScreen(SmoothCraftConfig.get()));
			}
		}

		while (toggleHud.wasPressed()) {
			SmoothCraftConfig cfg = SmoothCraftConfig.get();
			cfg.hud.enabled = !cfg.hud.enabled;
			changed = true;
			SmoothCraftClient.LOGGER.info("[SmoothCraft] 性能面板：{}", cfg.hud.enabled ? "开" : "关");
		}

		while (toggleMod.wasPressed()) {
			SmoothCraftConfig cfg = SmoothCraftConfig.get();
			cfg.enabled = !cfg.enabled;
			changed = true;
			if (!cfg.enabled) {
				PerfGovernor.reset();
			}
			SmoothCraftClient.LOGGER.info("[SmoothCraft] 模组总开关：{}", cfg.enabled ? "开" : "关");
		}

		while (reloadConfig.wasPressed()) {
			// 界面打开时不热重载：界面持有旧配置实例，替换后未保存的修改会丢失。
			if (MinecraftClient.getInstance().currentScreen == null) {
				SmoothCraftConfig.reload();
			}
		}

		if (changed) {
			SmoothCraftConfig.save();
		}
	}
}
