package com.smoothcraft.mixin;

import com.smoothcraft.server.ServerPerf;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 服务端远处实体降频。
 *
 * 注入点：ServerWorld#tickEntity —— 服务端给每个实体跑 tick 的入口，
 * 在 HEAD 取消就等于「这一 tick 不给这个实体算」，AI、物理、计时都会跳过一帧。
 * 因为只对掉落物 / 经验球生效，而且离玩家 32 格内不碰，玩家是感觉不到的。
 */
@Mixin(ServerWorld.class)
public class ServerThrottleMixin {
	@Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
	private void smoothcraft$throttleFarEntities(Entity entity, CallbackInfo ci) {
		if (ServerPerf.shouldThrottle(entity)) {
			ci.cancel();
		}
	}
}
