package com.marvvinekk.spaxers.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.EnumMap;

import com.marvvinekk.spaxers.item.EnhancedStickItem;
import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersItems {
	public static final Map<SpaxerTier, Supplier<Item>> SPAXERS = new EnumMap<>(SpaxerTier.class);
	public static final Supplier<Item> ENHANCED_STICK = register(BuiltInRegistries.ITEM, "enhanced_stick", EnhancedStickItem::new);

	static {
		for (SpaxerTier tier : SpaxerTier.values())
			SPAXERS.put(tier, register(BuiltInRegistries.ITEM, tier.id(), () -> new SpaxerItem(tier)));
	}

	private SpaxersItems() {
	}

	public static void register() {
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, new ResourceLocation(SpaxersMod.MODID, name), factory.get());
		return () -> value;
	}
}
