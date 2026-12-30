package io.github.velcheor137.crowdrender;

/** Признак упрощённой отрисовки, добавляется к LivingEntityRenderState миксином. */
public interface CrowdRenderState {
	boolean crowdrender$isSimplified();

	void crowdrender$setSimplified();
}
