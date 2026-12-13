package com.smoothcraft.mixin;

import com.smoothcraft.config.SmoothCraftConfig;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 可选：完全跳过云层绘制（默认关闭）。
 * 高空视野或云层密集时这一步的填充率开销不小，关掉能换几帧。
 */
@Mixin(CloudRenderer.class)
public class CloudSkipMixin {
	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
	private void smoothcraft$skipClouds(int color, CloudRenderMode mode, float ticks, Vec3d cameraPos,
										long gameTime, float partialTick, CallbackInfo ci) {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		if (cfg.enabled && cfg.rendering.disableClouds) {
			ci.cancel();
		}
	}
}
