package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.ModelBakeEvent;

import net.minecraft.item.Item;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.IBakedModel;

import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Side.CLIENT)
public final class SpaxerClientSetup {
	private SpaxerClientSetup() {
	}

	@SubscribeEvent
	public static void onModelRegistry(ModelRegistryEvent event) {
		model(SpaxersItems.ENHANCED_STICK);
		for (Item spaxer : SpaxersItems.SPAXERS.values())
			model(spaxer);
		RenderingRegistry.registerEntityRenderingHandler(SpaxerBoltEntity.class, SpaxerBoltRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(WhirlwindEntity.class, WhirlwindRenderer::new);
	}

	@SubscribeEvent
	public static void onModifyModels(ModelBakeEvent event) {
		for (Item spaxer : SpaxersItems.SPAXERS.values()) {
			ModelResourceLocation id = new ModelResourceLocation(spaxer.getRegistryName(), "inventory");
			IBakedModel model = event.getModelRegistry().getObject(id);
			if (model != null)
				event.getModelRegistry().putObject(id, EmptyHand.wrap(model));
		}
	}

	private static void model(Item item) {
		ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
	}
}
