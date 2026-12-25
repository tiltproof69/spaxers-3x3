package com.marvvinekk.spaxers.area;

import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.ArtifactVersion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;

import net.minecraft.resources.ResourceLocation;

import com.marvvinekk.spaxers.SpaxersMod;

public final class Family {
	private static final String[] ORDER = { "hammers", "double_axes", "spades", "spaxers" };
	private static final ArtifactVersion FIRST = new DefaultArtifactVersion("2.3");

	private Family() {
	}

	public static boolean isFamily(String namespace) {
		for (String mod : ORDER)
			if (mod.equals(namespace))
				return true;
		return false;
	}

	public static boolean active(String modid) {
		return ModList.get().getModContainerById(modid).map(c -> c.getModInfo().getVersion().compareTo(FIRST) >= 0).orElse(false);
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
			if (ModList.get().isLoaded(mod))
				return true;
		}
		return false;
	}

}
