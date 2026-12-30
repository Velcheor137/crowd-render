package io.github.velcheor137.crowdrender;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Поля, которых нет в файле, сохраняют значения по умолчанию. */
public final class CrowdConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("crowd-render");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** С какого числа мобов в кадре мод начинает работать. */
	public int minMobs = 60;
	/** Сколько одинаковых мобов рисовать в одном блоке. */
	public int maxPerBlock = 4;
	/** С какого расстояния в блоках упрощать мобов. */
	public int simplifyDistance = 24;
	/** Как часто обновлять позу упрощённых мобов, в миллисекундах. */
	public int updateIntervalMs = 100;

	public static CrowdConfig load(Path path) {
		try {
			if (Files.notExists(path)) {
				CrowdConfig defaults = new CrowdConfig();
				Files.createDirectories(path.getParent());
				Files.writeString(path, GSON.toJson(defaults));
				return defaults;
			}

			CrowdConfig config = GSON.fromJson(Files.readString(path), CrowdConfig.class);
			return config == null ? new CrowdConfig() : config.clamp();
		} catch (IOException | JsonParseException e) {
			LOGGER.error("Не удалось загрузить {}, используются настройки по умолчанию", path, e);
			return new CrowdConfig();
		}
	}

	private CrowdConfig clamp() {
		this.minMobs = Math.max(this.minMobs, 1);
		this.maxPerBlock = Math.max(this.maxPerBlock, 1);
		this.simplifyDistance = Math.max(this.simplifyDistance, 0);
		this.updateIntervalMs = Math.clamp(this.updateIntervalMs, 1, 1000);
		return this;
	}
}
