package io.github.velcheor137.crowdrender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CrowdConfigTest {
	@TempDir
	Path dir;

	private CrowdConfig load(String json) throws IOException {
		Path path = this.dir.resolve("config.json");
		Files.writeString(path, json);
		return CrowdConfig.load(path);
	}

	@Test
	void createsFileWithDefaults() {
		Path path = this.dir.resolve("config/crowd-render.json");
		assertEquals(60, CrowdConfig.load(path).minMobs);
		assertTrue(Files.exists(path));
		assertEquals(4, CrowdConfig.load(path).maxPerBlock);
	}

	@Test
	void missingFieldsKeepDefaults() throws IOException {
		CrowdConfig config = this.load("{\"minMobs\": 200}");
		assertEquals(200, config.minMobs);
		assertEquals(24, config.simplifyDistance);
	}

	@Test
	void clampsInvalidValues() throws IOException {
		CrowdConfig config = this.load("{\"minMobs\": -5, \"maxPerBlock\": 0, \"simplifyDistance\": -1, \"updateIntervalMs\": 0}");
		assertEquals(1, config.minMobs);
		assertEquals(1, config.maxPerBlock);
		assertEquals(0, config.simplifyDistance);
		assertEquals(1, config.updateIntervalMs);
	}

	@Test
	void brokenFileFallsBackToDefaultsAndIsKept() throws IOException {
		assertEquals(60, this.load("{oops").minMobs);
		assertEquals("{oops", Files.readString(this.dir.resolve("config.json")));
		assertEquals(60, this.load("").minMobs);
	}
}
