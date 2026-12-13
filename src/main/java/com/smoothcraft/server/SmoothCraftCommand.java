package com.smoothcraft.server;

import com.mojang.brigadier.CommandDispatcher;
import com.smoothcraft.config.SmoothCraftConfig;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

/**
 * /smoothcraft status   —— 查看实时 TPS / MSPT / 近一秒被降频的实体数
 * /smoothcraft reload   —— 热重载配置（不需要重启服）
 */
public final class SmoothCraftCommand {
	private SmoothCraftCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("smoothcraft")
			.then(CommandManager.literal("status").executes(ctx -> {
				SmoothCraftConfig cfg = SmoothCraftConfig.get();
				String msg = String.format(
					"SmoothCraft | TPS %.1f | MSPT %.1fms | 近1秒降频 %d 个实体 | 累计 %d | 阈值 %.0fms | %s",
					ServerPerf.tps(),
					ServerPerf.mspt(),
					ServerPerf.throttledLastSecond(),
					ServerPerf.throttledTotal(),
					cfg.serverThrottle.msptThreshold,
					cfg.enabled && cfg.serverThrottle.enabled ? "已启用" : "已关闭");
				ctx.getSource().sendFeedback(() -> Text.literal(msg), false);
				return 1;
			}))
			.then(CommandManager.literal("reload").executes(ctx -> {
				SmoothCraftConfig.reload();
				ctx.getSource().sendFeedback(() -> Text.literal("SmoothCraft 配置已重新加载"), true);
				return 1;
			}))
		);
	}
}
