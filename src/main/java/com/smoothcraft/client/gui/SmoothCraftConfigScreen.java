package com.smoothcraft.client.gui;

import com.smoothcraft.config.SmoothCraftConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/**
 * SmoothCraft 设置界面（1.21.11 分支）。
 *
 * 1.21.11 是经典的 Screen 模型：重写 render(DrawContext, mouseX, mouseY, delta)，
 * 控件用 ButtonWidget / CheckboxWidget / SliderWidget，通过 addDrawableChild 注册。
 *
 * 分页而不是滚动列表：每页最多 6 行，任何 GUI 缩放下都不会把控件挤出去。
 * 只放 1.21.11 分支已经实现的功能，不展示尚未移植的开关（避免「开了没效果」）。
 */
public class SmoothCraftConfigScreen extends Screen {
	private static final int ROW_HEIGHT = 22;
	private static final int PAGES = 4;

	private static final int COLOR_TITLE = 0xFFFFFFFF;
	private static final int COLOR_HINT = 0xFFA0A8B4;
	private static final int COLOR_WARN = 0xFFFF8A6B;

	private final SmoothCraftConfig cfg;
	private int page;

	public SmoothCraftConfigScreen(SmoothCraftConfig cfg) {
		super(Text.translatableWithFallback("smoothcraft.gui.title", "SmoothCraft 设置"));
		this.cfg = cfg;
	}

	@Override
	protected void init() {
		rebuild();
	}

	private void rebuild() {
		clearChildren();

		int left = this.width / 2 - 155;
		int boxX = left;
		int boxW = 148;
		int sliderX = left + 156;
		int sliderW = 154;
		int y = 44;

		switch (this.page) {
			case 0 -> {
				toggle(boxX, y, boxW, "entity_culling", "实体渲染剔除", cfg.entityCulling.enabled,
					v -> cfg.entityCulling.enabled = v);
				slider(sliderX, y, sliderW, "other_distance", "其他实体距离", 32, 256, 8,
					cfg.entityCulling.maxDistance, " 格", v -> cfg.entityCulling.maxDistance = v);
				y += ROW_HEIGHT;

				slider(boxX, y, boxW + sliderW + 2, "mob_distance", "生物剔除距离", 32, 256, 8,
					cfg.entityCulling.mobsDistance, " 格", v -> cfg.entityCulling.mobsDistance = v);
				y += ROW_HEIGHT;

				slider(boxX, y, boxW + sliderW + 2, "item_distance", "掉落物剔除距离", 8, 128, 4,
					cfg.entityCulling.itemsDistance, " 格", v -> cfg.entityCulling.itemsDistance = v);
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW, "name_tag", "名牌距离限制", cfg.nameTagCulling.enabled,
					v -> cfg.nameTagCulling.enabled = v);
				slider(sliderX, y, sliderW, "name_tag_distance", "距离", 8, 128, 4,
					cfg.nameTagCulling.maxDistance, " 格", v -> cfg.nameTagCulling.maxDistance = v);
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW, "shadow_culling", "阴影剔除", cfg.entityCulling.cullShadows,
					v -> cfg.entityCulling.cullShadows = v);
				slider(sliderX, y, sliderW, "shadow_distance", "距离", 16, 128, 8,
					cfg.entityCulling.shadowDistance, " 格", v -> cfg.entityCulling.shadowDistance = v);
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW + sliderW + 2, "keep_players", "玩家永远渲染（PVP 时看不到远处对手就别关）",
					cfg.entityCulling.keepPlayersAlways, v -> cfg.entityCulling.keepPlayersAlways = v);
			}
			case 1 -> {
				slider(boxX, y, boxW + sliderW + 2, "particle_budget", "每刻粒子预算", 16, 2000, 16,
					cfg.particleLimiting.maxPerTick, " 个", v -> cfg.particleLimiting.maxPerTick = v.intValue());
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW, "particle_budget_adaptive", "预算跟随掉帧收缩", cfg.particleLimiting.followAdaptive,
					v -> cfg.particleLimiting.followAdaptive = v);
				toggle(sliderX, y, sliderW, "particle_filter", "粒子距离过滤", cfg.particleFilter.enabled,
					v -> cfg.particleFilter.enabled = v);
				y += ROW_HEIGHT;

				slider(boxX, y, boxW + sliderW + 2, "particle_filter_distance", "粒子过滤距离", 8, 64, 4,
					cfg.particleFilter.maxDistance, " 格", v -> cfg.particleFilter.maxDistance = v);
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW + sliderW + 2, "disable_clouds", "关闭云层（省填充率，视觉有变化）",
					cfg.rendering.disableClouds, v -> cfg.rendering.disableClouds = v);
			}
			case 2 -> {
				toggle(boxX, y, boxW, "adaptive", "帧率守护", cfg.adaptive.enabled,
					v -> cfg.adaptive.enabled = v);
				slider(sliderX, y, sliderW, "target_fps", "目标帧率", 30, 240, 10,
					cfg.adaptive.targetFps, " FPS", v -> cfg.adaptive.targetFps = v.intValue());
				y += ROW_HEIGHT;

				slider(boxX, y, boxW + sliderW + 2, "min_scale", "收缩下限（占原距离的百分比）", 20, 100, 5,
					cfg.adaptive.minScale * 100.0D, " %", v -> cfg.adaptive.minScale = v / 100.0D);
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW, "server_throttle", "服务端远处实体降频", cfg.serverThrottle.enabled,
					v -> cfg.serverThrottle.enabled = v);
				slider(sliderX, y, sliderW, "mspt_threshold", "MSPT 阈值", 20, 100, 5,
					cfg.serverThrottle.msptThreshold, " ms", v -> cfg.serverThrottle.msptThreshold = v);
				y += ROW_HEIGHT;

				slider(boxX, y, boxW + sliderW + 2, "throttle_distance", "降频距离（玩家附近不降频）", 16, 96, 8,
					cfg.serverThrottle.maxDistance, " 格", v -> cfg.serverThrottle.maxDistance = v);
			}
			default -> {
				toggle(boxX, y, boxW, "hud", "性能面板（F8）", cfg.hud.enabled,
					v -> cfg.hud.enabled = v);
				slider(sliderX, y, sliderW, "hud_scale", "缩放", 50, 200, 5,
					cfg.hud.scalePercent, " %", v -> cfg.hud.scalePercent = v.floatValue());
				y += ROW_HEIGHT;

				toggle(boxX, y, boxW, "hud_background", "绘制背景", cfg.hud.background,
					v -> cfg.hud.background = v);
				slider(sliderX, y, sliderW, "hud_opacity", "背景不透明度", 0, 100, 5,
					cfg.hud.backgroundAlpha * 100.0D / 255.0D, " %",
					v -> cfg.hud.backgroundAlpha = (int) Math.round(v * 255.0D / 100.0D));
				y += ROW_HEIGHT;

				addDrawableChild(ButtonWidget.builder(
						Text.translatableWithFallback("smoothcraft.gui.hud_reset", "重置面板位置到左上角"),
						b -> {
							cfg.hud.x = 4;
							cfg.hud.y = 4;
						})
					.dimensions(boxX, y, boxW + sliderW + 2, 20).build());
			}
		}

		buildBottomBar(left);
	}

	private void buildBottomBar(int left) {
		int y = this.height - 30;

		addDrawableChild(ButtonWidget.builder(Text.literal("< 上一页"), b -> {
			if (this.page > 0) {
				this.page--;
				rebuild();
			}
		}).dimensions(left, y, 64, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("下一页 >"), b -> {
			if (this.page < PAGES - 1) {
				this.page++;
				rebuild();
			}
		}).dimensions(left + 68, y, 64, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("保存并关闭"), b -> {
			SmoothCraftConfig.save();
			this.close();
		}).dimensions(left + 148, y, 100, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("取消"), b -> {
			// 放弃本次修改：重新读盘，把内存里的配置还原成文件内容
			SmoothCraftConfig.load();
			this.close();
		}).dimensions(left + 252, y, 58, 20).build());
	}

	private void toggle(int x, int y, int w, String key, String fallback, boolean initial, Consumer<Boolean> setter) {
		addDrawableChild(CheckboxWidget.builder(label(key, fallback), this.client.textRenderer)
			.pos(x, y)
			.maxWidth(w)
			.checked(initial)
			.callback((checkbox, value) -> setter.accept(value))
			.build());
	}

	private void slider(int x, int y, int w, String key, String fallback, double min, double max, double step,
						double initial, String unit, Consumer<Double> setter) {
		addDrawableChild(new ValueSlider(x, y, w, label(key, fallback), min, max, step, initial, unit, setter));
	}

	/** 有翻译就用翻译，没有就退回中文原文（不会出现裸 key）。 */
	private static Text label(String key, String fallback) {
		return Text.translatableWithFallback("smoothcraft.opt." + key, fallback);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// 注意：1.21.11 的 Screen.renderWithTooltip 已经调用过 renderBackground（含背景模糊），
		// 这里不能再调一次 —— 同一帧模糊两次会抛 "Can only blur once per frame"，游戏内必崩。
		super.render(context, mouseX, mouseY, delta);

		int titleColor = COLOR_TITLE;
		context.drawCenteredTextWithShadow(this.client.textRenderer, this.title, this.width / 2, 18, titleColor);

		String pageInfo = String.format("第 %d / %d 页", this.page + 1, PAGES);
		context.drawCenteredTextWithShadow(this.client.textRenderer, pageInfo, this.width / 2, 32, COLOR_HINT);

		int left = this.width / 2 - 155;
		int hintY = this.height - 44;
		context.drawText(this.client.textRenderer, "改动即时生效，点「保存并关闭」写入配置文件",
			left, hintY, COLOR_HINT, false);

		if (!cfg.enabled) {
			context.drawText(this.client.textRenderer, "注意：总开关当前为关闭（F9 可切换），所有优化不会生效",
				left, hintY + 11, COLOR_WARN, false);
		}
	}

	@Override
	public void close() {
		// Esc 直接关闭时也把改动落盘，避免「看着改了其实没保存」
		SmoothCraftConfig.save();
		super.close();
	}

	/**
	 * 数值滑块：把 0~1 的归一化位置映射回 [min, max] 并取整到 step。
	 */
	private static final class ValueSlider extends SliderWidget {
		private final Text label;
		private final double min;
		private final double max;
		private final double step;
		private final String unit;
		private final Consumer<Double> setter;

		ValueSlider(int x, int y, int w, Text label, double min, double max, double step,
					double initial, String unit, Consumer<Double> setter) {
			super(x, y, w, 20, Text.empty(), (initial - min) / (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.step = step;
			this.unit = unit;
			this.setter = setter;
			updateMessage();
		}

		private double currentValue() {
			double raw = this.min + this.value * (this.max - this.min);
			return Math.round(raw / this.step) * this.step;
		}

		@Override
		protected void updateMessage() {
			setMessage(Text.literal(this.label.getString() + "：" + format(currentValue()) + this.unit));
		}

		@Override
		protected void applyValue() {
			this.setter.accept(currentValue());
		}

		private String format(double v) {
			if (this.step >= 1.0D) {
				return String.valueOf(Math.round(v));
			}
			return String.format("%.1f", v);
		}
	}
}
