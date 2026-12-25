package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.HumanoidModel;

import com.marvvinekk.spaxers.area.EmptyHand;

@Mixin(PlayerRenderer.class)
public abstract class ArmPoseMixin {
	@Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true, require = 0)
	private static void spaxers$emptyHand(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> info) {
		if (hand == InteractionHand.MAIN_HAND && !player.getMainHandItem().isEmpty() && EmptyHand.shown(player, player.getMainHandItem()).isEmpty())
			info.setReturnValue(HumanoidModel.ArmPose.EMPTY);
	}
}
