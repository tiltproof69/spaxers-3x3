package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Item;
import net.minecraft.client.renderer.model.ModelResourceLocation;

import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SpaxerClientSetup {
	private SpaxerClientSetup() {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(SpaxersEntities.WHIRLWIND.get(), WhirlwindRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(SpaxersEntities.BOLT.get(), SpaxerBoltRenderer::new);
	}

	@SubscribeEvent
	public static void onModifyModels(ModelBakeEvent event) {
		for (RegistryObject<Item> spaxer : SpaxersItems.SPAXERS.values())
			event.getModelRegistry().computeIfPresent(new ModelResourceLocation(spaxer.getId(), "inventory"), (id, model) -> EmptyHand.wrap(model));
	}
}
