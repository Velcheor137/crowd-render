package io.github.velcheor137.crowdrender.mixin;

import io.github.velcheor137.crowdrender.CrowdRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
abstract class LivingEntityRenderStateMixin implements CrowdRenderState {
	@Unique
	private boolean crowdrender$simplified;

	@Override
	public boolean crowdrender$isSimplified() {
		return this.crowdrender$simplified;
	}

	@Override
	public void crowdrender$setSimplified() {
		this.crowdrender$simplified = true;
	}
}
