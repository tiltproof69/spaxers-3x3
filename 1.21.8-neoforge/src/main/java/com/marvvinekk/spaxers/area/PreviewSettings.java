package com.marvvinekk.spaxers.area;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraft.client.Minecraft;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Writer;
import java.io.Reader;

final class PreviewSettings {
	private static final Logger LOGGER = LogManager.getLogger("spaxers");
	private static final String KEY = "areaPreview";
	private static boolean enabled = true;
	private static long stamp = Long.MIN_VALUE;
	private static long size = -1L;
	private static long checkedAt;

	private PreviewSettings() {
	}

	static boolean enabled() {
		long now = System.currentTimeMillis();
		if (stamp == Long.MIN_VALUE || now - checkedAt > 1000L) {
			checkedAt = now;
			reload(false);
		}
		return enabled;
	}

	static boolean toggle() {
		checkedAt = System.currentTimeMillis();
		reload(true);
		set(!enabled);
		return enabled;
	}

	static void set(boolean on) {
		enabled = on;
		Path file = file("3x3-tools-client.properties");
		try {
			Files.createDirectories(file.getParent());
			Properties properties = new Properties();
			properties.setProperty(KEY, Boolean.toString(on));
			try (Writer writer = Files.newBufferedWriter(file)) {
				properties.store(writer, "3x3 Tools client settings, shared by Hammers, Double Axes, Spades and Spaxers. areaPreview = blueprint of the blocks a swing will break (right-click with a tool to toggle)");
			}
			stamp = Files.getLastModifiedTime(file).toMillis();
			size = Files.size(file);
		} catch (Exception e) {
			LOGGER.warn("Could not save {}", file, e);
		}
	}

	private static void reload(boolean force) {
		Path file = file("3x3-tools-client.properties");
		try {
			if (Files.isRegularFile(file)) {
				long modified = Files.getLastModifiedTime(file).toMillis();
				long length = Files.size(file);
				if (force || modified != stamp || length != size) {
					stamp = modified;
					size = length;
					enabled = read(file);
				}
			} else if (stamp == Long.MIN_VALUE) {
				Path legacy = file("hammers-client.properties");
				enabled = !Files.isRegularFile(legacy) || read(legacy);
				stamp = 0L;
			}
		} catch (Exception e) {
			LOGGER.warn("Could not read {}", file, e);
		}
	}

	private static boolean read(Path file) throws Exception {
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(file)) {
			properties.load(reader);
		}
		return Boolean.parseBoolean(properties.getProperty(KEY, "true"));
	}

	private static Path file(String name) {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(name);
	}
}
