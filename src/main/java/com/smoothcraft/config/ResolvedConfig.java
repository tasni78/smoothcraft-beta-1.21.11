package com.smoothcraft.config;

import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 把配置里的字符串 ID 解析成注册表对象集合，并缓存起来。
 *
 * 粒子/实体的判断是在每帧、每刻的热路径上跑的，每次都做字符串比较或注册表查找会白白吃 CPU。
 * 解析一次成 Set 之后，判断就是一次哈希查找。
 */
public final class ResolvedConfig {
	private static SmoothCraftConfig cachedConfig;
	private static List<String> cachedParticleIds;
	private static List<String> cachedEntityIds;

	private static Set<ParticleType<?>> particleTypes = Collections.emptySet();
	private static Set<EntityType<?>> entityTypes = Collections.emptySet();

	private ResolvedConfig() {
	}

	public static Set<ParticleType<?>> particleTypes() {
		refreshIfNeeded();
		return particleTypes;
	}

	public static Set<EntityType<?>> entityTypes() {
		refreshIfNeeded();
		return entityTypes;
	}

	private static synchronized void refreshIfNeeded() {
		SmoothCraftConfig cfg = SmoothCraftConfig.get();
		List<String> pids = cfg.particleFilter.types;
		List<String> eids = cfg.serverThrottle.entityTypes;

		// 配置对象或列表被替换（热重载）时才重新解析
		if (cfg == cachedConfig && pids == cachedParticleIds && eids == cachedEntityIds) {
			return;
		}

		cachedConfig = cfg;
		cachedParticleIds = pids;
		cachedEntityIds = eids;

		Set<ParticleType<?>> particles = new LinkedHashSet<>();
		if (pids != null) {
			for (String raw : pids) {
				Identifier id = Identifier.tryParse(raw == null ? "" : raw.trim());
				if (id == null) {
					continue;
				}
				ParticleType<?> type = Registries.PARTICLE_TYPE.get(id);
				if (type != null) {
					particles.add(type);
				}
			}
		}
		particleTypes = Collections.unmodifiableSet(particles);

		Set<EntityType<?>> entities = new LinkedHashSet<>();
		if (eids != null) {
			for (String raw : eids) {
				Identifier id = Identifier.tryParse(raw == null ? "" : raw.trim());
				if (id == null) {
					continue;
				}
				EntityType<?> type = Registries.ENTITY_TYPE.get(id);
				if (type != null) {
					entities.add(type);
				}
			}
		}
		entityTypes = Collections.unmodifiableSet(entities);
	}
}
