package com.smoothcraft.gametest;

import com.smoothcraft.client.gui.SmoothCraftConfigScreen;
import com.smoothcraft.config.SmoothCraftConfig;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 客户端自动化测试：在游戏内打开设置界面并点击控件。
 * 用于回归「点按钮闪退」：1.21.11 的 Screen.renderWithTooltip 已调用过 renderBackground，
 * 界面若在 render() 里再调一次会触发 "Can only blur once per frame"。
 */
public class SmoothCraftGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("smoothcraft-gametest");

	@Override
	public void runTest(ClientGameTestContext context) {
		LOGGER.info("[TEST] 创建并进入世界");
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);

			LOGGER.info("[TEST] 游戏内打开设置界面");
			context.setScreen(() -> new SmoothCraftConfigScreen(SmoothCraftConfig.get()));
			context.waitTicks(5);
			context.takeScreenshot("gui_page0");

			LOGGER.info("[TEST] 点击下一页");
			context.clickScreenButton("下一页 >");
			context.waitTicks(5);
			context.takeScreenshot("gui_page1");

			context.clickScreenButton("下一页 >");
			context.waitTicks(3);
			context.clickScreenButton("下一页 >");
			context.waitTicks(3);
			context.takeScreenshot("gui_page3");

			LOGGER.info("[TEST] 点击保存并关闭");
			context.clickScreenButton("保存并关闭");
			context.waitTicks(5);

			LOGGER.info("[TEST] 完成");
		}
	}
}
