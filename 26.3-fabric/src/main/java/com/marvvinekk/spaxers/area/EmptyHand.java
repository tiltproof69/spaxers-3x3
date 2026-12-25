package com.marvvinekk.spaxers.area;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.HumanoidModel;

@Environment(EnvType.CLIENT)
public final class EmptyHand {
	private EmptyHand() {
	}

	public static ItemStack shown(LivingEntity holder, ItemStack stack) {
		return holder != null && WhirlwindEntity.isAway(holder, stack) ? ItemStack.EMPTY : stack;
	}

	public static void onExtract(LivingEntity holder, AvatarRenderState state) {
		if (!WhirlwindEntity.isAway(holder, holder.getMainHandItem()))
			return;
		if (holder.getMainArm() == HumanoidArm.RIGHT) {
			state.rightHandItemState.clear();
			state.rightHandItemStack = ItemStack.EMPTY;
			state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
		} else {
			state.leftHandItemState.clear();
			state.leftHandItemStack = ItemStack.EMPTY;
			state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
		}
	}
}
