package com.marvvinekk.spaxers.init;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.CreativeModeTabEvent;
import net.minecraftforge.common.CreativeModeTabRegistry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SpaxersTabs {
	private SpaxersTabs() {
	}

	@SubscribeEvent
	public static void register(CreativeModeTabEvent.Register event) {
		if (Family.isLead())
			event.registerCreativeModeTab(new ResourceLocation(SpaxersMod.MODID, SpaxersMod.MODID), builder -> builder
					.title(Component.translatable(Family.together() ? "item_group.spaxers.family" : "item_group.spaxers.spaxers"))
					.icon(() -> new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get()))
					.displayItems((parameters, output) -> {
						for (SpaxerTier tier : SpaxerTier.values()) {
							if (tier == SpaxerTier.ENHANCED_WOODEN && !Family.higherLoaded())
								output.accept(SpaxersItems.ENHANCED_STICK.get());
							output.accept(SpaxersItems.SPAXERS.get(tier).get());
						}
					}));
	}

	@SubscribeEvent
	public static void buildContents(CreativeModeTabEvent.BuildContents event) {
		ResourceLocation lead = new ResourceLocation(Family.lead(), Family.lead());
		if (event.getTab() == CreativeModeTabs.TOOLS_AND_UTILITIES || (!Family.isLead() && lead.equals(CreativeModeTabRegistry.getName(event.getTab()))))
			for (SpaxerTier tier : SpaxerTier.values())
				event.accept(SpaxersItems.SPAXERS.get(tier).get());
	}
}
