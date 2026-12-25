package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.EnumMap;

import com.marvvinekk.spaxers.item.EnhancedStickItem;
import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, SpaxersMod.MODID);
	public static final Map<SpaxerTier, RegistryObject<Item>> SPAXERS = new EnumMap<>(SpaxerTier.class);
	public static final RegistryObject<Item> ENHANCED_STICK = REGISTRY.register("enhanced_stick", EnhancedStickItem::new);

	static {
		for (SpaxerTier tier : SpaxerTier.values())
			SPAXERS.put(tier, REGISTRY.register(tier.id(), () -> new SpaxerItem(tier)));
	}

	private SpaxersItems() {
	}
}
