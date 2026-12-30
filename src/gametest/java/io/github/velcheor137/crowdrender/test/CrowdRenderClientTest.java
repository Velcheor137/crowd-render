package io.github.velcheor137.crowdrender.test;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.velcheor137.crowdrender.Crowd;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.EntityTypes;

@SuppressWarnings("UnstableApiUsage")
public final class CrowdRenderClientTest implements FabricClientGameTest {
	private static final int BLOCKS = 10;
	private static final int PER_BLOCK = 20;
	private static final int TOTAL = BLOCKS * PER_BLOCK;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamerule max_entity_cramming 0");
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 0.5 -58 0.5 0 10");

			// Половина толпы вблизи, половина дальше порога упрощения.
			for (int block = 0; block < BLOCKS; block++) {
				int z = block < BLOCKS / 2 ? 8 : 32;

				for (int i = 0; i < PER_BLOCK; i++) {
					server.runCommand("summon minecraft:husk %d.5 -60 %d.5 {NoAI:1b,PersistenceRequired:1b,equipment:{mainhand:{id:\"minecraft:iron_sword\"}}}"
							.formatted(block % (BLOCKS / 2) * 2 - 4, z));
				}
			}

			server.runCommand("summon minecraft:husk 0.5 -60 8.5 {NoAI:1b,CustomName:\"Named\"}");
			world.getConnection().waitForClientboundEntityUpdates(EntityTypes.HUSK);
			world.getConnection().waitForChunksRender();
			context.waitTicks(20);

			assertStats(context, TOTAL, TOTAL - BLOCKS * 4);
			assertRendered(context, BLOCKS * 4 + 1);
			context.takeScreenshot("crowd-on");
			assertNoSpikeAfterTurn(context);

			context.getInput().pressKey(InputConstants.KEY_F8);
			context.waitTicks(5);
			assertRendered(context, TOTAL + 1);
			context.takeScreenshot("crowd-off");

			context.getInput().pressKey(InputConstants.KEY_F8);
			context.waitTicks(5);
			assertRendered(context, BLOCKS * 4 + 1);
		}
	}

	/** При повороте к толпе ни один кадр не должен рисовать её целиком. */
	private static void assertNoSpikeAfterTurn(ClientGameTestContext context) {
		context.getInput().lookAt(180, 10);
		context.waitTicks(10);
		assertRendered(context, 0);
		context.getInput().lookAt(0, 10);

		for (int tick = 0; tick < 5; tick++) {
			context.waitTick();
			context.runOnClient(client -> {
				int rendered = client.gameRenderer.gameRenderState().levelRenderState.lastEntityRenderStateCount;

				if (rendered > BLOCKS * 4 + 1 + 60) {
					throw new AssertionError("после поворота нарисовано %d мобов".formatted(rendered));
				}
			});
		}

		assertRendered(context, BLOCKS * 4 + 1);
	}

	private static void assertStats(ClientGameTestContext context, int seen, int hidden) {
		context.runOnClient(client -> {
			assertEquals("seen", seen, Crowd.limiter().lastSeen());
			assertEquals("hidden", hidden, Crowd.limiter().lastHidden());
		});
	}

	private static void assertRendered(ClientGameTestContext context, int expected) {
		context.runOnClient(client -> assertEquals("rendered", expected, client.gameRenderer.gameRenderState().levelRenderState.lastEntityRenderStateCount));
	}

	private static void assertEquals(String name, int expected, int actual) {
		if (expected != actual) {
			throw new AssertionError("%s: ожидалось %d, получено %d".formatted(name, expected, actual));
		}
	}
}
