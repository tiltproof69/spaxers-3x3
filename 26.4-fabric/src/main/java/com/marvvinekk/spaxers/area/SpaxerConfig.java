package com.marvvinekk.spaxers.area;

public final class SpaxerConfig {
	private static final ConfigFile FILE = new ConfigFile("spaxers-common.toml");
	public static final ConfigFile.Bool AREA = FILE.define("area", "enabled", true, "Spaxers break a 3x3 (5x5 with Seismic Shift) of anything a pickaxe, axe, shovel or hoe can mine. Off = they break, strip and path one block at a time. Vein Crusher, Timber and Landslide keep working.");
	public static final ConfigFile.Bool FUSION = FILE.define("fusion", "enabled", true, "A hammer, a double axe and a spade of the same tier fuse into a spaxer, keeping their enchantments (needs Hammers, Double Axes and Spades).");
	public static final ConfigFile.Bool TRICKS = FILE.define("tricks", "enabled", true, "Vein Crusher, Timber and Landslide work on spaxers that carry them.");
	public static final ConfigFile.Int VEIN_LIMIT = FILE.defineInRange("tricks", "veinLimit", 32, 1, 512, "Most extra ore blocks one Vein Crusher swing can take.");
	public static final ConfigFile.Int TIMBER_LIMIT = FILE.defineInRange("tricks", "timberLimit", 128, 1, 1024, "Most logs one Timber swing can take.");
	public static final ConfigFile.Bool TIMBER_REPLANT = FILE.define("tricks", "timberReplant", true, "After Timber fells a tree, a sapling of that tree is planted.");
	public static final ConfigFile.Bool TIMBER_FAST_LEAVES = FILE.define("tricks", "timberFastLeafDecay", true, "After Timber fells a tree, its leaves fall at once instead of decaying slowly.");
	public static final ConfigFile.Int LANDSLIDE_LIMIT = FILE.defineInRange("tricks", "landslideLimit", 32, 1, 512, "Most falling blocks one Landslide swing can take.");
	public static final ConfigFile.Bool POWERS = FILE.define("powers", "enabled", true, "Thunderstrike, Whirlwind and Quake work on spaxers that carry them.");
	public static final ConfigFile.Bool WHIRLWIND = FILE.define("powers", "whirlwind", true, "Whirlwind throws the spaxer at the mob you right-click.");
	public static final ConfigFile.Dbl WHIRLWIND_DAMAGE = FILE.defineInRange("powers", "whirlwindDamageMultiplier", 1.5D, 0.0D, 10.0D, "Whirlwind damage as a multiple of the spaxer's attack damage.");
	public static final ConfigFile.Int WHIRLWIND_COOLDOWN = FILE.defineInRange("powers", "whirlwindCooldown", 60, 0, 1200, "Whirlwind cooldown in ticks.");
	public static final ConfigFile.Int WHIRLWIND_COST = FILE.defineInRange("powers", "whirlwindDurability", 6, 0, 100, "Durability used per Whirlwind throw.");

	private SpaxerConfig() {
	}

	public static void load() {
		FILE.load();
	}
}
