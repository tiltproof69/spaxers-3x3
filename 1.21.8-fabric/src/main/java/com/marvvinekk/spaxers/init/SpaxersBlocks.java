package com.marvvinekk.spaxers.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;

import com.marvvinekk.spaxers.area.SpaxerLightBlock;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersBlocks {
	public static final Supplier<Block> SPAXER_LIGHT = register(BuiltInRegistries.BLOCK, "spaxer_light", SpaxerLightBlock::new);

	private SpaxersBlocks() {
	}

	public static void register() {
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, name), factory.get());
		return () -> value;
	}
}
