package io.github.velcheor137.crowdrender.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.velcheor137.crowdrender.CrowdRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.DolphinCarryingItemLayer;
import net.minecraft.client.renderer.entity.layers.FoxHeldItemLayer;
import net.minecraft.client.renderer.entity.layers.IronGolemCrackinessLayer;
import net.minecraft.client.renderer.entity.layers.IronGolemFlowerLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SheepWoolUndercoatLayer;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
	@WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V"))
	private boolean crowdrender$skipDetails(RenderLayer<?, ?> layer, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, EntityRenderState state, float yRot, float xRot) {
		return !((CrowdRenderState) state).crowdrender$isSimplified() || !crowdrender$isDetail(layer);
	}

	/** Только мелочи, почти незаметные издалека: шерсть, броня, глаза и одежда жителей остаются. */
	@Unique
	private static boolean crowdrender$isDetail(RenderLayer<?, ?> layer) {
		return layer instanceof ItemInHandLayer
				|| layer instanceof CrossedArmsItemLayer
				|| layer instanceof WitchItemLayer
				|| layer instanceof FoxHeldItemLayer
				|| layer instanceof PandaHoldsItemLayer
				|| layer instanceof DolphinCarryingItemLayer
				|| layer instanceof CatCollarLayer
				|| layer instanceof WolfCollarLayer
				|| layer instanceof SheepWoolUndercoatLayer
				|| layer instanceof IronGolemCrackinessLayer
				|| layer instanceof IronGolemFlowerLayer;
	}
}
