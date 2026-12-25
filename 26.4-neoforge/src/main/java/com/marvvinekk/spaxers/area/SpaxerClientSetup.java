package com.marvvinekk.spaxers.area;

import net.minecraft.world.entity.Avatar;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.api.distmarker.Dist;

import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.SpaxersMod;

@EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
public final class SpaxerClientSetup {
	private SpaxerClientSetup() {
	}

	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		event.register(ClientRegistries.ENTITY_RENDERER, SpaxersEntities.WHIRLWIND.getId(), () -> (EntityRendererProvider<WhirlwindEntity>) WhirlwindRenderer::new);
		event.register(ClientRegistries.ENTITY_RENDERER, SpaxersEntities.BOLT.getId(), () -> (EntityRendererProvider<SpaxerBoltEntity>) SpaxerBoltRenderer::new);
	}

	@SubscribeEvent
	public static void onRegisterStateModifiers(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				EmptyHand.onExtract(avatar, state);
			}
		});
	}
}
