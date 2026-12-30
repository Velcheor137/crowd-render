package io.github.velcheor137.crowdrender.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.velcheor137.crowdrender.Crowd;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Iris необязателен, а его код может измениться, поэтому require = 0: тогда тени просто рисуются как раньше. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shadows.ShadowRenderer")
abstract class IrisShadowRendererMixin {
	@Inject(method = "extractVisibleEntities", at = @At("HEAD"), require = 0)
	private void crowdrender$beginFrame(CallbackInfo ci) {
		Crowd.beginShadowFrame();
	}

	@ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z"), require = 0)
	private boolean crowdrender$mergeCrowd(boolean visible, @Local Entity entity) {
		return visible && Crowd.shouldDrawShadow(entity);
	}

	@WrapOperation(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"), require = 0)
	private EntityRenderState crowdrender$reuseState(EntityRenderDispatcher dispatcher, Entity entity, float partialTicks, Operation<EntityRenderState> original) {
		return Crowd.extractShadow(entity, partialTicks, original, dispatcher);
	}
}
