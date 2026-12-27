package com.marvvinekk.spaxers;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ClientModInitializer;

import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.area.WhirlwindRenderer;
import com.marvvinekk.spaxers.area.SpaxerBoltRenderer;
import com.marvvinekk.spaxers.area.AreaPreviewClient;

@Environment(EnvType.CLIENT)
public class SpaxersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(SpaxersEntities.WHIRLWIND.get(), WhirlwindRenderer::new);
		EntityRendererRegistry.register(SpaxersEntities.BOLT.get(), SpaxerBoltRenderer::new);
		AreaPreviewClient.init();
	}
}
