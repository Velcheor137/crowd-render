package io.github.velcheor137.crowdrender;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/**
 * Считает мобов в кадре и ограничивает число одинаковых мобов, которые рисуются в одном блоке.
 */
public final class CrowdLimiter {
	private final Object2IntOpenHashMap<Cell> drawn = new Object2IntOpenHashMap<>();
	private boolean active;
	private int seen;
	private int hidden;
	private int lastSeen;
	private int lastHidden;

	/** Решение принимается по прошлому кадру. Порог выключения ниже на 20%, чтобы режим не мигал на границе. */
	public void beginFrame(int minMobs) {
		this.active = this.seen >= (this.active ? minMobs - minMobs / 5 : minMobs);
		this.lastSeen = this.seen;
		this.lastHidden = this.hidden;
		this.seen = 0;
		this.hidden = 0;
		this.drawn.clear();
	}

	/** Ширина входит в ключ, чтобы детёныши и слизни разных размеров не сливались со взрослыми. */
	public boolean shouldDraw(Object type, int x, int y, int z, float width, int maxPerBlock) {
		this.seen++;

		if (!this.active || this.drawn.addTo(new Cell(type, x, y, z, width), 1) < maxPerBlock) {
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
