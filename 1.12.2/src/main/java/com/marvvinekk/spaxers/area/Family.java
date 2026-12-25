package com.marvvinekk.spaxers.area;

import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.common.versioning.ComparableVersion;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.Loader;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;

import com.marvvinekk.spaxers.SpaxersMod;

public final class Family {
	private static final String[] ORDER = { "hammers", "double_axes", "spades", "spaxers" };
	private static final String[] TOOLS = { "_hammer", "_double_axe", "_spade", "_spaxer" };
	private static final ComparableVersion FIRST = new ComparableVersion("2.3");

	private Family() {
	}

	public static boolean isFamily(String namespace) {
		return index(namespace) >= 0;
	}

	public static boolean active(String modid) {
		ModContainer mod = Loader.instance().getIndexedModList().get(modid);
		return mod != null && new ComparableVersion(mod.getVersion()).compareTo(FIRST) >= 0;
	}

	public static boolean isLight(IBlockState state) {
		ResourceLocation id = state.getBlock().getRegistryName();
		return id != null && isFamily(id.getResourceDomain()) && id.getResourcePath().endsWith("_light");
	}

	public static String lead() {
		for (String mod : ORDER)
			if (mod.equals(SpaxersMod.MODID) || active(mod))
				return mod;
		return SpaxersMod.MODID;
	}

	public static boolean isLead() {
		return SpaxersMod.MODID.equals(lead());
	}

	public static boolean together() {
		for (String mod : ORDER)
			if (!mod.equals(SpaxersMod.MODID) && active(mod))
				return true;
		return false;
	}

	public static boolean higherLoaded() {
		for (String mod : ORDER) {
			if (mod.equals(SpaxersMod.MODID))
				return false;
			if (Loader.isModLoaded(mod))
				return true;
		}
		return false;
	}

	public static String tabLabel(String mod) {
		return "hammers".equals(mod) ? "tabhammers" : mod + "." + mod;
	}

	public static boolean isTool(ItemStack stack, String mod) {
		if (stack == null || stack.isEmpty() || stack.getItem().getRegistryName() == null)
			return false;
		ResourceLocation id = stack.getItem().getRegistryName();
		int i = index(id.getResourceDomain());
		return i >= 0 && id.getResourceDomain().equals(mod) && id.getResourcePath().endsWith(TOOLS[i]);
	}

	public static boolean isAreaTool(ItemStack stack) {
		for (String mod : ORDER)
			if (isTool(stack, mod))
				return true;
		return false;
	}

	public static boolean supports(String enchantment, ItemStack stack) {
		switch (enchantment) {
			case "vein_crusher" :
			case "thunderstrike" :
				return isTool(stack, "hammers") || isTool(stack, "spaxers");
			case "timber" :
			case "whirlwind" :
				return isTool(stack, "double_axes") || isTool(stack, "spaxers");
			case "landslide" :
			case "quake" :
				return isTool(stack, "spades") || isTool(stack, "spaxers");
			default :
				return isAreaTool(stack);
		}
	}

	private static int index(String namespace) {
		for (int i = 0; i < ORDER.length; i++)
			if (ORDER[i].equals(namespace))
				return i;
		return -1;
	}
}
