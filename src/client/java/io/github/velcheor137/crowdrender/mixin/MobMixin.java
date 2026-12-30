package io.github.velcheor137.crowdrender.mixin;

import io.github.velcheor137.crowdrender.CrowdMob;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mob.class)
abstract class MobMixin implements CrowdMob {
	@Unique
	private @Nullable EntityRenderState crowdrender$state;
	@Unique
	private long crowdrender$period;

	@Override
	public @Nullable EntityRenderState crowdrender$getState() {
		return this.crowdrender$state;
	}

	@Override
	public long crowdrender$getPeriod() {
		return this.crowdrender$period;
	}

	@Override
	public void crowdrender$store(EntityRenderState state, long period) {
		this.crowdrender$state = state;
		this.crowdrender$period = period;
	}
}
