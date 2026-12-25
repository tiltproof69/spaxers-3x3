package com.marvvinekk.spaxers;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import com.marvvinekk.spaxers.area.SpaxerBoltEntity;
import com.marvvinekk.spaxers.area.WhirlwindEntity;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ClientModInitializer;

import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.area.WhirlwindRenderer;
import com.marvvinekk.spaxers.area.SpaxerBoltRenderer;
import com.marvvinekk.spaxers.area.AreaPreview;

@Environment(EnvType.CLIENT)
public class SpaxersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Identifier.fromNamespaceAndPath("spaxers", "whirlwind"), (EntityRendererProvider<WhirlwindEntity>) WhirlwindRenderer::new);
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Identifier.fromNamespaceAndPath("spaxers", "spaxer_bolt"), (EntityRendererProvider<SpaxerBoltEntity>) SpaxerBoltRenderer::new);
		AreaPreview.init();
	}
}
