package com.marvvinekk.spaxers.area;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.entity.Avatar;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.entity.ClientAvatarEntity;

import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.SpaxersMod;

@EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
public final class SpaxerClientSetup {
	private SpaxerClientSetup() {
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(SpaxersEntities.WHIRLWIND.get(), WhirlwindRenderer::new);
		event.registerEntityRenderer(SpaxersEntities.BOLT.get(), SpaxerBoltRenderer::new);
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
