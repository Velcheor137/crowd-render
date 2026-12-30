package io.github.velcheor137.crowdrender;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jspecify.annotations.Nullable;

/** Сохранённое состояние отрисовки, добавляется к Mob миксином. */
public interface CrowdMob {
	@Nullable EntityRenderState crowdrender$getState();

	long crowdrender$getPeriod();

	void crowdrender$store(EntityRenderState state, long period);
}
