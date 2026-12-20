package com.lanvexplayz.catminer;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** Simple settings stored in config/catminer.properties. */
public final class CatConfig {
	public enum Trigger { ALL_ITEMS, EMPTY_HAND }

	public enum Who { EVERYONE, ONLY_ME }

	public static boolean enabled = true;
	public static Trigger trigger = Trigger.ALL_ITEMS;
	public static Who who = Who.EVERYONE;
	/** Cat size multiplier. */
	public static float scale = 1.0f;
	/** Animation speed multiplier. */
	public static float speed = 1.0f;
	/** Ticks the cat stays after your last swing. */
	public static int holdTicks = 8;

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("catminer.properties");
	}

	public static void load() {
		Path p = path();
		if (!Files.exists(p)) {
			save();
			return;
		}
		try (Reader r = Files.newBufferedReader(p)) {
			Properties props = new Properties();
			props.load(r);
			enabled = Boolean.parseBoolean(props.getProperty("enabled", "true"));
			trigger = parse(Trigger.class, props.getProperty("trigger"), Trigger.ALL_ITEMS);
			who = parse(Who.class, props.getProperty("who"), Who.EVERYONE);
			scale = clamp(parseFloat(props.getProperty("scale"), 1.0f), 0.25f, 3.0f);
			speed = clamp(parseFloat(props.getProperty("speed"), 1.0f), 0.25f, 4.0f);
			holdTicks = (int) clamp(parseFloat(props.getProperty("holdTicks"), 8), 2, 40);
		} catch (IOException | RuntimeException ignored) {
			// keep defaults
		}
	}

	public static void save() {
		Properties props = new Properties();
		props.setProperty("enabled", Boolean.toString(enabled));
		props.setProperty("trigger", trigger.name());
		props.setProperty("who", who.name());
		props.setProperty("scale", Float.toString(scale));
		props.setProperty("speed", Float.toString(speed));
		props.setProperty("holdTicks", Integer.toString(holdTicks));
		try (Writer w = Files.newBufferedWriter(path())) {
			props.store(w, "Cat Miner settings");
		} catch (IOException ignored) {
			// best effort
		}
	}

	private static <E extends Enum<E>> E parse(Class<E> type, String value, E fallback) {
		if (value == null) {
			return fallback;
		}
		try {
			return Enum.valueOf(type, value.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			return fallback;
		}
	}

	private static float parseFloat(String s, float fallback) {
		try {
			return s == null ? fallback : Float.parseFloat(s.trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static float clamp(float v, float lo, float hi) {
		return Math.max(lo, Math.min(hi, v));
	}

	private CatConfig() {
	}
}
