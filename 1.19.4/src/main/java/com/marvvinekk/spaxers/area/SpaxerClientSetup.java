package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.item.Item;
import net.minecraft.client.resources.model.ModelResourceLocation;

import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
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
		for (RegistryObject<Item> spaxer : SpaxersItems.SPAXERS.values())
			event.getModels().computeIfPresent(new ModelResourceLocation(spaxer.getId(), "inventory"), (id, model) -> EmptyHand.wrap(model));
	}
}
