package com.marvvinekk.spaxers.area;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;

public final class ConfigFile {
	private static final Logger LOGGER = LogManager.getLogger(ConfigFile.class);
	private final String name;
	private final List<Value<?>> values = new ArrayList<>();

	ConfigFile(String name) {
		this.name = name;
	}

	public abstract static class Value<T> {
		final String section;
		final String key;
		final String comment;
		final T fallback;
		T value;

		Value(String section, String key, T fallback, String comment) {
			this.section = section;
			this.key = key;
			this.fallback = fallback;
			this.comment = comment;
			this.value = fallback;
		}

		public T get() {
			return value;
		}

		abstract T parse(String raw);

		String range() {
			return null;
		}
	}

	public static final class Bool extends Value<Boolean> {
		Bool(String section, String key, boolean fallback, String comment) {
			super(section, key, fallback, comment);
		}

		@Override
		Boolean parse(String raw) {
			return "true".equalsIgnoreCase(raw) ? Boolean.TRUE : "false".equalsIgnoreCase(raw) ? Boolean.FALSE : null;
		}
	}

	public static final class Int extends Value<Integer> {
		private final int min;
		private final int max;

		Int(String section, String key, int fallback, int min, int max, String comment) {
			super(section, key, fallback, comment);
			this.min = min;
			this.max = max;
		}

		@Override
		Integer parse(String raw) {
			try {
				int v = Integer.parseInt(raw);
				return v < min || v > max ? null : v;
			} catch (NumberFormatException e) {
				return null;
			}
		}

		@Override
		String range() {
			return min + " ~ " + max;
		}
	}

	public static final class Dbl extends Value<Double> {
		private final double min;
		private final double max;

		Dbl(String section, String key, double fallback, double min, double max, String comment) {
			super(section, key, fallback, comment);
			this.min = min;
			this.max = max;
		}

		@Override
		Double parse(String raw) {
			try {
				double v = Double.parseDouble(raw);
				return v >= min && v <= max ? v : null;
			} catch (NumberFormatException e) {
				return null;
			}
		}

		@Override
		String range() {
			return min + " ~ " + max;
		}
	}

	Bool define(String section, String key, boolean fallback, String comment) {
		return add(new Bool(section, key, fallback, comment));
	}

	Int defineInRange(String section, String key, int fallback, int min, int max, String comment) {
		return add(new Int(section, key, fallback, min, max, comment));
	}

	Dbl defineInRange(String section, String key, double fallback, double min, double max, String comment) {
		return add(new Dbl(section, key, fallback, min, max, comment));
	}

	private <V extends Value<?>> V add(V value) {
		values.add(value);
		return value;
	}

	void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(name);
		Map<String, String> read = new HashMap<>();
		boolean unreadable = false;
		try {
			if (Files.isRegularFile(file)) {
				String section = "";
				for (String line : Files.readAllLines(file)) {
					int comment = line.indexOf('#');
					String t = (comment < 0 ? line : line.substring(0, comment)).strip();
					if (t.isEmpty())
						continue;
					if (t.startsWith("[") && t.endsWith("]")) {
						section = t.substring(1, t.length() - 1).strip();
						continue;
					}
					int eq = t.indexOf('=');
					if (eq > 0)
						read.put(section + "." + t.substring(0, eq).strip(), t.substring(eq + 1).strip());
				}
			}
		} catch (Exception e) {
			LOGGER.warn("Could not read {}, using defaults", file, e);
			unreadable = true;
		}
		boolean missing = false;
		for (Value<?> v : values) {
			String raw = read.remove(v.section + "." + v.key);
			missing |= raw == null;
			unreadable |= raw != null && !set(v, raw);
		}
		for (String unknown : read.keySet()) {
			LOGGER.warn("{}: there is no setting {}", name, unknown);
			unreadable = true;
		}
		if (missing && !unreadable)
			save(file);
	}

	private <T> boolean set(Value<T> v, String raw) {
		T parsed = v.parse(raw);
		v.value = parsed == null ? v.fallback : parsed;
		if (parsed == null)
			LOGGER.warn("{}: can't use {}.{} = {}, taking {}{}. The file stays as it is.", name, v.section, v.key, raw, v.fallback, v.range() == null ? "" : " (allowed: " + v.range() + ")");
		return parsed != null;
	}

	private void save(Path file) {
		StringBuilder out = new StringBuilder("#Read when the game starts, so restart it after a change.\n");
		String section = null;
		for (Value<?> v : values) {
			if (!v.section.equals(section)) {
				if (section != null)
					out.append('\n');
				section = v.section;
				out.append('[').append(section).append("]\n");
			}
			out.append("\t#").append(v.comment).append('\n');
			if (v.range() != null)
				out.append("\t#Range: ").append(v.range()).append('\n');
			out.append('\t').append(v.key).append(" = ").append(v.value).append('\n');
		}
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, out.toString());
		} catch (Exception e) {
			LOGGER.warn("Could not save {}", file, e);
		}
	}
}
