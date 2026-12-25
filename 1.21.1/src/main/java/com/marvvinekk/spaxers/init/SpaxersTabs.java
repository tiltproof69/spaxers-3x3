package com.marvvinekk.spaxers.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

@EventBusSubscriber(modid = SpaxersMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class SpaxersTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SpaxersMod.MODID);

	static {
		if (Family.isLead())
			REGISTRY.register(SpaxersMod.MODID, () -> CreativeModeTab.builder()
					.title(Component.translatable(Family.together() ? "item_group.spaxers.family" : "item_group.spaxers.spaxers"))
					.icon(() -> new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get()))
					.displayItems((parameters, output) -> {
						for (SpaxerTier tier : SpaxerTier.values()) {
							if (tier == SpaxerTier.ENHANCED_WOODEN && !Family.higherLoaded())
								output.accept(SpaxersItems.ENHANCED_STICK.get());
							output.accept(SpaxersItems.SPAXERS.get(tier).get());
						}
					}).build());
	}

	private SpaxersTabs() {
	}

	@SubscribeEvent
	public static void buildContents(BuildCreativeModeTabContentsEvent event) {
		ResourceKey<CreativeModeTab> lead = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(Family.lead(), Family.lead()));
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || (!Family.isLead() && event.getTabKey().equals(lead)))
			for (SpaxerTier tier : SpaxerTier.values())
				event.accept(SpaxersItems.SPAXERS.get(tier).get());
	}
}
