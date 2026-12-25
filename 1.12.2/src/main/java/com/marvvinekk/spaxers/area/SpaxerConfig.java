package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.common.config.Config;

import com.marvvinekk.spaxers.SpaxersMod;

@Config(modid = SpaxersMod.MODID, name = "spaxers-common")
public final class SpaxerConfig {
	@Config.Comment("The 3x3 area")
	public static final Area area = new Area();
	@Config.Comment("Fusion")
	public static final Fusion fusion = new Fusion();
	@Config.Comment("Mining tricks")
	public static final Tricks tricks = new Tricks();
	@Config.Comment("Right-click powers")
	public static final Powers powers = new Powers();

	private SpaxerConfig() {
	}

	public static final class Area {
		@Config.Comment("Spaxers break a 3x3 (5x5 with Seismic Shift) of anything a pickaxe, axe or shovel can mine. Off = they break and path one block at a time. Vein Crusher, Timber and Landslide keep working.")
		public boolean enabled = true;
		@Config.Comment("Blocks the area never takes, by id (e.g. minecraft:bookshelf). The lists of Hammers, Double Axes and Spades count as well. The block you hit still breaks.")
		public String[] blacklist = {};
	}

	public static final class Fusion {
		@Config.Comment("A hammer, a double axe and a spade of the same tier fuse into a spaxer, keeping their enchantments (needs Hammers, Double Axes and Spades).")
		public boolean enabled = true;
	}

	public static final class Tricks {
		@Config.Comment("Vein Crusher, Timber and Landslide work on spaxers that carry them.")
		public boolean enabled = true;
		@Config.Comment("Most extra ore blocks one Vein Crusher swing can take.")
		@Config.RangeInt(min = 1, max = 512)
		public int veinLimit = 32;
		@Config.Comment("Most logs one Timber swing can take.")
		@Config.RangeInt(min = 1, max = 1024)
		public int timberLimit = 128;
		@Config.Comment("After Timber fells a tree, a sapling of that tree is planted.")
		public boolean timberReplant = true;
		@Config.Comment("After Timber fells a tree, its leaves fall at once instead of decaying slowly.")
		public boolean timberFastLeafDecay = true;
		@Config.Comment("Most falling blocks one Landslide swing can take.")
		@Config.RangeInt(min = 1, max = 512)
		public int landslideLimit = 32;
	}

	public static final class Powers {
		@Config.Comment("Thunderstrike, Whirlwind and Quake work on spaxers that carry them.")
		public boolean enabled = true;
		@Config.Comment("Whirlwind throws the spaxer at the mob you right-click.")
		public boolean whirlwind = true;
		@Config.Comment("Whirlwind damage as a multiple of the spaxer's attack damage.")
		@Config.RangeDouble(min = 0.0D, max = 10.0D)
		public double whirlwindDamageMultiplier = 1.5D;
		@Config.Comment("Whirlwind cooldown in ticks.")
		@Config.RangeInt(min = 0, max = 1200)
		public int whirlwindCooldown = 60;
		@Config.Comment("Durability used per Whirlwind throw.")
		@Config.RangeInt(min = 0, max = 100)
		public int whirlwindDurability = 6;
	}

	@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
	public static final class Sync {
		private Sync() {
		}

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if (SpaxersMod.MODID.equals(event.getModID()))
				ConfigManager.sync(SpaxersMod.MODID, Config.Type.INSTANCE);
		}
	}
}
