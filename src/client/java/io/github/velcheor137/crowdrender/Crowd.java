package io.github.velcheor137.crowdrender;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public final class Crowd {
	private static final CrowdLimiter LIMITER = new CrowdLimiter();
	private static CrowdConfig config = new CrowdConfig();
	private static boolean enabled = true;
	private static long frameTimeMs;

	private Crowd() {
	}

	static void init(CrowdConfig loaded) {
		config = loaded;
	}

	public static boolean toggle() {
		enabled = !enabled;
		return enabled;
	}

	public static CrowdLimiter limiter() {
		return LIMITER;
	}

	public static void beginFrame() {
		frameTimeMs = Util.getMillis();
		LIMITER.beginFrame(config.minMobs);
	}

	/** Вызывается только для сущностей, которые игра и другие моды уже признали видимыми. */
	public static boolean shouldDraw(Entity entity) {
		if (!enabled || !(entity instanceof Mob mob) || isProtected(mob)) {
			return true;
		}

		BlockPos pos = mob.blockPosition();
		return LIMITER.shouldDraw(mob.getType(), pos.getX(), pos.getY(), pos.getZ(), mob.getBbWidth(), config.maxPerBlock);
	}

	/** Для дальних мобов в толпе повторно использует состояние из прошлых кадров, обновляя только позицию. */
	public static EntityRenderState extract(Entity entity, float partialTicks, Operation<EntityRenderState> original, Object extractor) {
		if (!enabled || !LIMITER.isActive() || !(entity instanceof Mob mob) || isProtected(mob)) {
			return original.call(extractor, entity, partialTicks);
		}

		double distanceSq = Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(mob);

		if (distanceSq < Mth.square(config.simplifyDistance)) {
			return original.call(extractor, entity, partialTicks);
		}

		CrowdMob cache = (CrowdMob) mob;
		// Сдвиг по id разносит обновления разных мобов по кадрам.
		long period = (frameTimeMs + mob.getId() * 37L) / config.updateIntervalMs;
		EntityRenderState state = cache.crowdrender$getState();

		if (state == null || cache.crowdrender$getPeriod() != period) {
			state = original.call(extractor, entity, partialTicks);

			if (state instanceof CrowdRenderState crowdState) {
				crowdState.crowdrender$setSimplified();
			}

			cache.crowdrender$store(state, period);
			return state;
		}

		state.x = Mth.lerp(partialTicks, mob.xOld, mob.getX());
		state.y = Mth.lerp(partialTicks, mob.yOld, mob.getY());
		state.z = Mth.lerp(partialTicks, mob.zOld, mob.getZ());
		state.distanceToCameraSq = distanceSq;
		return state;
	}

	private static boolean isProtected(Mob mob) {
		Minecraft minecraft = Minecraft.getInstance();
		return mob == minecraft.crosshairPickEntity
				|| mob.hasCustomName()
				|| mob.isVehicle()
				|| mob.isPassenger()
				|| mob.isLeashed()
				|| mob instanceof EnderDragon
				|| mob instanceof WitherBoss
				|| minecraft.shouldEntityAppearGlowing(mob);
	}
}
