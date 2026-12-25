package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.Avatar;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

import com.marvvinekk.spaxers.area.EmptyHand;

@Mixin(AvatarRenderer.class)
public abstract class ThirdPersonHandMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"), require = 0)
	private void spaxers$emptyHand(Avatar player, AvatarRenderState state, float partialTick, CallbackInfo info) {
		EmptyHand.onExtract(player, state);
	}
}
