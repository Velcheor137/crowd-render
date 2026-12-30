package io.github.velcheor137.crowdrender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrowdLimiterTest {
	private static final int MIN_MOBS = 10;
	private static final int MAX_PER_BLOCK = 4;

	private final CrowdLimiter limiter = new CrowdLimiter();

	private int drawFrame(int mobs) {
		this.limiter.beginFrame(MIN_MOBS);
		return this.draw("cow", 0, 0.9F, mobs);
	}

	private int draw(String type, int x, float width, int mobs) {
		int drawn = 0;

		for (int i = 0; i < mobs; i++) {
			if (this.limiter.shouldDraw(type, x, 64, 0, width, MAX_PER_BLOCK)) {
				drawn++;
			}
		}

		return drawn;
	}

	@Test
	void mergesDenseCrowdStartingFromFirstFrame() {
		assertEquals(MIN_MOBS - 1, this.drawFrame(30));
		assertEquals(MAX_PER_BLOCK, this.drawFrame(30));
		this.limiter.beginFrame(MIN_MOBS);
		assertEquals(30, this.limiter.lastSeen());
		assertEquals(26, this.limiter.lastHidden());
	}

	@Test
	void turningBackToCrowdDoesNotDrawItWhole() {
		this.drawFrame(1000);
		this.drawFrame(0);
		this.drawFrame(0);
		assertFalse(this.limiter.isActive());
		assertEquals(MIN_MOBS - 1, this.drawFrame(1000));
	}

	@Test
	void smallGroupIsNotTouched() {
		this.drawFrame(MIN_MOBS - 1);
		assertEquals(MIN_MOBS - 1, this.drawFrame(MIN_MOBS - 1));
		assertFalse(this.limiter.isActive());
	}

	@Test
	void differentTypesBlocksAndSizesAreCountedSeparately() {
		this.drawFrame(30);
		this.limiter.beginFrame(MIN_MOBS);
		assertEquals(MAX_PER_BLOCK, this.draw("cow", 0, 0.9F, 10));
		assertEquals(MAX_PER_BLOCK, this.draw("pig", 0, 0.9F, 10));
		assertEquals(MAX_PER_BLOCK, this.draw("cow", 1, 0.9F, 10));
		assertEquals(MAX_PER_BLOCK, this.draw("cow", 0, 0.45F, 10));
	}

	@Test
	void staysActiveSlightlyBelowThreshold() {
		this.drawFrame(MIN_MOBS);
		this.drawFrame(MIN_MOBS - 2);
		this.drawFrame(MIN_MOBS - 3);
		assertTrue(this.limiter.isActive());
		this.drawFrame(MIN_MOBS - 1);
		assertFalse(this.limiter.isActive());
	}
}
