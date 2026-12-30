package io.github.velcheor137.crowdrender;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public final class CrowdRenderClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Crowd.init(CrowdConfig.load(FabricLoader.getInstance().getConfigDir().resolve("crowd-render.json")));

		KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.crowd-render.toggle", InputConstants.KEY_F8, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.consumeClick()) {
				// Числа относятся к последнему кадру до переключения.
				CrowdLimiter limiter = Crowd.limiter();
				Component message = Crowd.toggle()
						? Component.translatable("crowd-render.enabled")
						: Component.translatable("crowd-render.disabled", limiter.lastHidden(), limiter.lastSeen());
				client.gui.hud.setOverlayMessage(message, false);
			}
		});
	}
}
