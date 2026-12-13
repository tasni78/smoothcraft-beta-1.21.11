package com.smoothcraft.mixin;

import com.smoothcraft.client.PerfGovernor;
import com.smoothcraft.client.Stats;
import com.smoothcraft.config.ResolvedConfig;
import com.smoothcraft.config.SmoothCraftConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/**
 * 按距离过滤指定粒子（火把火焰、各类烟、营火烟、岩浆滴落…）。
 *
 * 注入点：ParticleManager#addParticle(ParticleEffect, x,y,z, vx,vy,vz) —— 粒子「真正被创建」的入口。
 * 返回 null 时上层已做判空（原版对未知粒子类型就返回 null），所以直接返回 null 是官方允许的路径。
 */
@Mixin(ParticleManager.class)
public class ParticleFilterMixin {
	@Inject(
		method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
		at = @At("HEAD"), cancellable = true)
	private void smoothcraft$filterFarParticles(ParticleEffect effect, double x, double y, double z,
												double velocityX, double velocityY, double velocityZ,
												CallbackInfoReturnable<Particle> cir) {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		if (!cfg.enabled || !cfg.particleFilter.enabled) {
			return;
		}

		Set<ParticleType<?>> filtered = ResolvedConfig.particleTypes();
		if (filtered.isEmpty()) {
			return;
		}
		if (!filtered.contains(effect.getType())) {
			return;
		}

		PlayerEntity player = MinecraftClient.getInstance().player;
		if (player == null) {
			return;
		}

		double max = PerfGovernor.scale(cfg.particleFilter.maxDistance);
		if (player.squaredDistanceTo(x, y, z) > max * max) {
			Stats.filteredParticles++;
			cir.setReturnValue(null);
		}
	}
}
