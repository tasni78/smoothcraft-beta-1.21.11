package com.smoothcraft.client;

import com.smoothcraft.config.SmoothCraftConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/**
 * 性能面板：显示帧率、剔除统计、自适应比例。
 *
 * 1.21.11 走 Fabric 的 HudRenderCallback，绘制用 DrawContext。
 */
public final class PerfHud implements HudRenderCallback {
	private static final int BG_RGB = 0x0B1420;
	private static final int TITLE_COLOR = 0xFF60E2FF;
	private static final int TEXT_COLOR = 0xFFE8E8E8;
	private static final int WARN_COLOR = 0xFFFF8A6B;
	public static final int LINE_HEIGHT = 10;
	public static final int PADDING = 3;

	@Override
	public void onHudRender(DrawContext g, RenderTickCounter tickCounter) {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		if (!cfg.enabled || !cfg.hud.enabled) {
			return;
		}

		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.player == null || mc.options.hudHidden) {
			return;
		}

		TextRenderer font = mc.textRenderer;
		float scale = cfg.hud.scale();
		String[] lines = lines();
		int width = panelWidth(font, lines);
		int height = lines.length * LINE_HEIGHT;

		int x = clamp(cfg.hud.x, 0, Math.max(0, g.getScaledWindowWidth() - Math.round(width * scale)));
		int y = clamp(cfg.hud.y, 0, Math.max(0, g.getScaledWindowHeight() - Math.round(height * scale)));

		int bgAlpha = cfg.hud.effectiveAlpha();
		if (bgAlpha > 0) {
			int color = (bgAlpha << 24) | BG_RGB;
			g.fill(
				x - PADDING,
				y - PADDING,
				x + Math.round(width * scale) + PADDING + 1,
				y + Math.round(height * scale) + PADDING,
				color);
		}

		g.getMatrices().pushMatrix();
		g.getMatrices().scale(scale, scale);

		// 缩放后要反向折算坐标，视觉上才仍然落在 (x, y)
		int tx = Math.round(x / scale);
		int ty = Math.round(y / scale);

		for (int i = 0; i < lines.length; i++) {
			int color;
			if (i == 0) {
				color = TITLE_COLOR;
			} else if (i == lines.length - 1) {
				color = PerfGovernor.struggling() ? WARN_COLOR : TEXT_COLOR;
			} else {
				color = TEXT_COLOR;
			}
			g.drawText(font, lines[i], tx, ty + i * LINE_HEIGHT, color, false);
		}

		g.getMatrices().popMatrix();
	}

	/** 面板内容宽度（未缩放，单位 GUI 像素）。 */
	public static int panelWidth(TextRenderer font) {
		return panelWidth(font, lines());
	}

	private static int panelWidth(TextRenderer font, String[] lines) {
		int width = 0;
		for (String line : lines) {
			width = Math.max(width, font.getWidth(line));
		}
		return width;
	}

	/** 面板内容高度（未缩放）。 */
	public static int panelHeight() {
		return lines().length * LINE_HEIGHT;
	}

	private static String[] lines() {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		MinecraftClient mc = MinecraftClient.getInstance();
		float scale = PerfGovernor.scale();
		int percent = Math.round(scale * 100.0F);

		return new String[]{
			"SmoothCraft  " + (mc == null ? 0 : mc.getCurrentFps()) + " FPS",
			"剔除  实体 " + Stats.culledEntitiesPerSec + "  阴影 " + Stats.culledShadowsPerSec,
			"粒子  丢弃 " + Stats.droppedParticlesPerSec + "  距离过滤 " + Stats.filteredParticlesPerSec + " / 秒",
			"自适应 " + percent + "%   实体距离 " + Math.round(PerfGovernor.scale(cfg.entityCulling.maxDistance)) + " 格"
		};
	}

	/** 把面板夹在屏幕内，避免拖动后跑到看不见的地方。 */
	public static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
