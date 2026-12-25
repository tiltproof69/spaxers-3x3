package com.marvvinekk.spaxers.area;

import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

import com.marvvinekk.spaxers.SpaxersMod;

public final class Family {
	private static final String[] ORDER = { "hammers", "double_axes", "spades", "spaxers" };
	private static final Version FIRST = parse("2.3");

	private Family() {
	}

	public static boolean isFamily(String namespace) {
		for (String mod : ORDER)
			if (mod.equals(namespace))
				return true;
		return false;
	}

	public static boolean active(String modid) {
		return FabricLoader.getInstance().getModContainer(modid).map(c -> c.getMetadata().getVersion().compareTo(FIRST) >= 0).orElse(false);
	}

	public static boolean isLight(BlockState state) {
		ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		return isFamily(id.getNamespace()) && id.getPath().endsWith("_light");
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
			if (FabricLoader.getInstance().isModLoaded(mod))
				return true;
		}
		return false;
	}

	public static void addPacks() {
		if (isLead())
			addPack("family_lead");
		if (higherLoaded())
			addPack("family_follower");
	}

	private static void addPack(String pack) {
		FabricLoader.getInstance().getModContainer(SpaxersMod.MODID).filter(container -> container.findPath("resourcepacks/" + pack).isPresent()).ifPresent(container -> ResourceManagerHelper.registerBuiltinResourcePack(
				ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, pack), container, Component.literal("Spaxers 3x3! " + pack.replace('_', ' ')), ResourcePackActivationType.ALWAYS_ENABLED));
	}

	private static Version parse(String version) {
		try {
			return Version.parse(version);
		} catch (VersionParsingException e) {
			throw new IllegalStateException(e);
		}
	}
}
