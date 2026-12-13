package com.smoothcraft.mixin;

import com.smoothcraft.client.PerfGovernor;
import com.smoothcraft.client.Stats;
import com.smoothcraft.config.SmoothCraftConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 实体渲染剔除。
 *
 * 注入点：EntityRenderer#shouldRender —— 1.21.11 里每个渲染器判断「这个实体这一帧画不画」的统一入口
 * （EntityRenderDispatcher 本身没有这个方法了）。返回 false 等于这一帧不画，不影响实体逻辑。
 */
@Mixin(EntityRenderer.class)
public class EntityCullMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void smoothcraft$cullFarEntities(Entity entity, Frustum frustum, double camX, double camY, double camZ,
											 CallbackInfoReturnable<Boolean> cir) {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		if (!cfg.enabled || !cfg.entityCulling.enabled) {
			return;
		}

		MinecraftClient mc = MinecraftClient.getInstance();
		// 自己 / 正在观察的实体 / 第一人称手部 永远不能剔除
		if (entity == mc.getCameraEntity() || entity == mc.player) {
			return;
		}

		if (smoothcraft$isTooFar(cfg, entity, camX, camY, camZ)) {
			Stats.culledEntities++;
			cir.setReturnValue(false);
		}
	}

	@Unique
	private static boolean smoothcraft$isTooFar(SmoothCraftConfig cfg, Entity entity,
												double camX, double camY, double camZ) {
		double threshold;
		if (entity instanceof PlayerEntity) {
			if (cfg.entityCulling.keepPlayersAlways) {
				return false;
			}
			threshold = cfg.entityCulling.playersDistance;
		} else if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity) {
			threshold = cfg.entityCulling.itemsDistance;
		} else if (entity instanceof LivingEntity) {
			threshold = cfg.entityCulling.mobsDistance;
		} else {
			threshold = cfg.entityCulling.maxDistance;
		}

		double max = PerfGovernor.scale(threshold);
		return entity.squaredDistanceTo(camX, camY, camZ) > max * max;
	}
}
