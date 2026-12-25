package com.marvvinekk.spaxers.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.EnumMap;

import com.marvvinekk.spaxers.item.EnhancedStickItem;
import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(SpaxersMod.MODID);
	public static final Map<SpaxerTier, DeferredItem<Item>> SPAXERS = new EnumMap<>(SpaxerTier.class);
	public static final DeferredItem<Item> ENHANCED_STICK = REGISTRY.registerItem("enhanced_stick", EnhancedStickItem::new);

	static {
		for (SpaxerTier tier : SpaxerTier.values())
			SPAXERS.put(tier, REGISTRY.registerItem(tier.id(), properties -> new SpaxerItem(tier, properties)));
	}

	private SpaxersItems() {
	}
}
