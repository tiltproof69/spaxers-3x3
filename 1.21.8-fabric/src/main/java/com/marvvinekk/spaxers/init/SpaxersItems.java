package com.marvvinekk.spaxers.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import java.util.function.Function;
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
	public static final Supplier<Item> ENHANCED_STICK = item("enhanced_stick", EnhancedStickItem::new);

	static {
		for (SpaxerTier tier : SpaxerTier.values())
			SPAXERS.put(tier, item(tier.id(), properties -> new SpaxerItem(tier, properties)));
	}

	private SpaxersItems() {
	}

	public static void register() {
	}

	private static Supplier<Item> item(String name, Function<Item.Properties, Item> factory) {
		Item item = Items.registerItem(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, name)), factory);
		return () -> item;
	}
}
