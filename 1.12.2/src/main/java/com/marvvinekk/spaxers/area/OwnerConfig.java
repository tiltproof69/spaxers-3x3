package com.marvvinekk.spaxers.area;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.lang.reflect.Field;

final class OwnerConfig {
	static final String HAMMERS = "com.marvvinekk.hammers.area.HammerConfig";
	static final String DOUBLE_AXES = "com.marvvinekk.doubleaxes.area.AxeConfig";
	static final String SPADES = "com.marvvinekk.spades.area.SpadeConfig";
	private static final Logger LOGGER = LogManager.getLogger(OwnerConfig.class);
	private static final String[] NONE = {};
	private static final Map<String, Supplier<Object>> SETTINGS = new ConcurrentHashMap<>();

	private OwnerConfig() {
	}

	static boolean on(String config, String setting) {
		return !Boolean.FALSE.equals(read(config, setting));
	}

	static double number(String config, String setting, double usual) {
		Object value = read(config, setting);
		return value instanceof Number ? ((Number) value).doubleValue() : usual;
	}

	static String[] blacklist(String config) {
		Object value = read(config, "area.blacklist");
		return value instanceof String[] ? (String[]) value : NONE;
	}

	private static Object read(String config, String setting) {
		return SETTINGS.computeIfAbsent(config + "." + setting, k -> find(config, setting)).get();
	}

	private static Supplier<Object> find(String config, String setting) {
		try {
			String[] names = setting.split("\\.");
			Object group = Class.forName(config).getField(names[0]).get(null);
			Field field = group.getClass().getField(names[1]);
			return () -> {
				try {
					return field.get(group);
				} catch (ReflectiveOperationException e) {
					return null;
				}
			};
		} catch (ClassNotFoundException e) {
		} catch (ReflectiveOperationException | LinkageError e) {
			LOGGER.warn("Can't read {} of {}, spaxers use the usual value", setting, config);
		}
		return () -> null;
	}
}
