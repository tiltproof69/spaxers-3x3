package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.player.AbstractClientPlayer;

import com.marvvinekk.spaxers.area.EmptyHand;

@Mixin(PlayerRenderer.class)
public abstract class ThirdPersonHandMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V", at = @At("TAIL"), require = 0)
	private void spaxers$emptyHand(AbstractClientPlayer player, PlayerRenderState state, float partialTick, CallbackInfo info) {
		EmptyHand.onExtract(player, state);
	}
}
