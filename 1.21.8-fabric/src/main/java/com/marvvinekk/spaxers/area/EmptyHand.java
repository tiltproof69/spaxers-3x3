package com.marvvinekk.spaxers.area;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.model.HumanoidModel;

@Environment(EnvType.CLIENT)
public final class EmptyHand {
	private EmptyHand() {
	}

	public static ItemStack shown(LivingEntity holder, ItemStack stack) {
		return holder != null && WhirlwindEntity.isAway(holder, stack) ? ItemStack.EMPTY : stack;
	}

	public static void onExtract(LivingEntity holder, PlayerRenderState state) {
		if (!WhirlwindEntity.isAway(holder, holder.getMainHandItem()))
			return;
		if (holder.getMainArm() == HumanoidArm.RIGHT) {
			state.rightHandItem.clear();
			state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
		} else {
			state.leftHandItem.clear();
			state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
		}
	}
}
