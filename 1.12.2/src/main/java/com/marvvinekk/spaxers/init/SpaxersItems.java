package com.marvvinekk.spaxers.init;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.item.Item;

import java.util.Map;
import java.util.EnumMap;

import com.marvvinekk.spaxers.item.EnhancedStickItem;
import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class SpaxersItems {
	public static final Map<SpaxerTier, Item> SPAXERS = new EnumMap<>(SpaxerTier.class);
	public static Item ENHANCED_STICK;

	private SpaxersItems() {
	}

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event) {
		SpaxersTabs.load();
		ENHANCED_STICK = new EnhancedStickItem();
		event.getRegistry().register(ENHANCED_STICK);
		for (SpaxerTier tier : SpaxerTier.values()) {
			Item axe = new SpaxerItem(tier);
			SPAXERS.put(tier, axe);
			event.getRegistry().register(axe);
		}
	}
}
