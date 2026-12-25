package com.marvvinekk.spaxers.area;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SpaxerConfig {
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue AREA;
	public static final ForgeConfigSpec.BooleanValue FUSION;
	public static final ForgeConfigSpec.BooleanValue TRICKS;
	public static final ForgeConfigSpec.IntValue VEIN_LIMIT;
	public static final ForgeConfigSpec.IntValue TIMBER_LIMIT;
	public static final ForgeConfigSpec.BooleanValue TIMBER_REPLANT;
	public static final ForgeConfigSpec.BooleanValue TIMBER_FAST_LEAVES;
	public static final ForgeConfigSpec.IntValue LANDSLIDE_LIMIT;
	public static final ForgeConfigSpec.BooleanValue POWERS;
	public static final ForgeConfigSpec.BooleanValue WHIRLWIND;
	public static final ForgeConfigSpec.DoubleValue WHIRLWIND_DAMAGE;
	public static final ForgeConfigSpec.IntValue WHIRLWIND_COOLDOWN;
	public static final ForgeConfigSpec.IntValue WHIRLWIND_COST;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		builder.push("area");
		AREA = builder.comment("Spaxers break a 3x3 (5x5 with Seismic Shift) of anything a pickaxe, axe, shovel or hoe can mine. Off = they break, strip and path one block at a time. Vein Crusher, Timber and Landslide keep working.").define("enabled", true);
		builder.pop().push("fusion");
		FUSION = builder.comment("A hammer, a double axe and a spade of the same tier fuse into a spaxer, keeping their enchantments (needs Hammers, Double Axes and Spades).").define("enabled", true);
		builder.pop().push("tricks");
		TRICKS = builder.comment("Vein Crusher, Timber and Landslide work on spaxers that carry them.").define("enabled", true);
		VEIN_LIMIT = builder.comment("Most extra ore blocks one Vein Crusher swing can take.").defineInRange("veinLimit", 32, 1, 512);
		TIMBER_LIMIT = builder.comment("Most logs one Timber swing can take.").defineInRange("timberLimit", 128, 1, 1024);
		TIMBER_REPLANT = builder.comment("After Timber fells a tree, a sapling of that tree is planted.").define("timberReplant", true);
		TIMBER_FAST_LEAVES = builder.comment("After Timber fells a tree, its leaves fall at once instead of decaying slowly.").define("timberFastLeafDecay", true);
		LANDSLIDE_LIMIT = builder.comment("Most falling blocks one Landslide swing can take.").defineInRange("landslideLimit", 32, 1, 512);
		builder.pop().push("powers");
		POWERS = builder.comment("Thunderstrike, Whirlwind and Quake work on spaxers that carry them.").define("enabled", true);
		WHIRLWIND = builder.comment("Whirlwind throws the spaxer at the mob you right-click.").define("whirlwind", true);
		WHIRLWIND_DAMAGE = builder.comment("Whirlwind damage as a multiple of the spaxer's attack damage.").defineInRange("whirlwindDamageMultiplier", 1.5D, 0.0D, 10.0D);
		WHIRLWIND_COOLDOWN = builder.comment("Whirlwind cooldown in ticks.").defineInRange("whirlwindCooldown", 60, 0, 1200);
		WHIRLWIND_COST = builder.comment("Durability used per Whirlwind throw.").defineInRange("whirlwindDurability", 6, 0, 100);
		builder.pop();
		SPEC = builder.build();
	}

	private SpaxerConfig() {
	}
}
