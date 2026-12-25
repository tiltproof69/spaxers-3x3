package com.marvvinekk.spaxers.area;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.item.Item;
import net.minecraft.client.resources.model.ModelResourceLocation;

import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.SpaxersMod;

@EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SpaxerClientSetup {
	private SpaxerClientSetup() {
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(SpaxersEntities.WHIRLWIND.get(), WhirlwindRenderer::new);
		event.registerEntityRenderer(SpaxersEntities.BOLT.get(), SpaxerBoltRenderer::new);
	}

	@SubscribeEvent
	public static void onModifyModels(ModelEvent.ModifyBakingResult event) {
		for (DeferredItem<Item> spaxer : SpaxersItems.SPAXERS.values())
			event.getModels().computeIfPresent(new ModelResourceLocation(spaxer.getId(), "inventory"), (id, model) -> EmptyHand.wrap(model));
	}
}
