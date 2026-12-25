package com.marvvinekk.spaxers.init;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersTabs {
	private SpaxersTabs() {
	}

	public static void register() {
		if (Family.isLead())
			Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(SpaxersMod.MODID, SpaxersMod.MODID), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
					.title(Component.translatable(Family.together() ? "item_group.spaxers.family" : "item_group.spaxers.spaxers"))
					.icon(() -> new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get()))
					.displayItems((parameters, output) -> {
						for (SpaxerTier tier : SpaxerTier.values()) {
							if (tier == SpaxerTier.ENHANCED_WOODEN && !Family.higherLoaded())
								output.accept(SpaxersItems.ENHANCED_STICK.get());
							output.accept(SpaxersItems.SPAXERS.get(tier).get());
						}
					}).build());
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
			for (SpaxerTier tier : SpaxerTier.values())
				entries.accept(SpaxersItems.SPAXERS.get(tier).get());
		});
		if (!Family.isLead())
			CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(Family.lead(), Family.lead()))).register(entries -> {
				for (SpaxerTier tier : SpaxerTier.values())
					entries.accept(SpaxersItems.SPAXERS.get(tier).get());
			});
	}
}
