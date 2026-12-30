package io.github.velcheor137.crowdrender;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/**
 * Считает мобов в кадре и ограничивает число одинаковых мобов, которые рисуются в одном блоке.
 */
public final class CrowdLimiter {
	private final Object2IntOpenHashMap<Cell> drawn = new Object2IntOpenHashMap<>();
	private int minMobs;
	private boolean active;
	private int seen;
	private int hidden;
	private int lastSeen;
	private int lastHidden;

	/** Порог выключения ниже на 20%, чтобы режим не мигал на границе. */
	public void beginFrame(int minMobs) {
		this.minMobs = minMobs;
		this.active = this.active && this.seen >= minMobs - minMobs / 5;
		this.lastSeen = this.seen;
		this.lastHidden = this.hidden;
		this.seen = 0;
		this.hidden = 0;
		this.drawn.clear();
	}

	/** Ширина входит в ключ, чтобы детёныши и слизни разных размеров не сливались со взрослыми. */
	public boolean shouldDraw(Object type, int x, int y, int z, float width, int maxPerBlock) {
		this.seen++;

		// Включаемся прямо посреди кадра: иначе при повороте к толпе первый кадр рисовал бы её целиком.
		if (this.seen >= this.minMobs) {
			this.active = true;
		}

		if (this.drawn.addTo(new Cell(type, x, y, z, width), 1) < maxPerBlock || !this.active) {
			return true;
		}

		this.hidden++;
		return false;
	}

	public boolean isActive() {
		return this.active;
	}

	/** Сколько мобов было в прошлом кадре, включая скрытых. */
	public int lastSeen() {
		return this.lastSeen;
	}

	public int lastHidden() {
		return this.lastHidden;
	}

	private record Cell(Object type, int x, int y, int z, float width) {
	}
}
