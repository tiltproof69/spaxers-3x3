package com.marvvinekk.spaxers.area;

import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

import com.marvvinekk.spaxers.SpaxersMod;

@EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
public final class EmptyHand {
	private EmptyHand() {
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onRenderHand(RenderHandEvent event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || event.getHand() != InteractionHand.MAIN_HAND || !WhirlwindEntity.isAway(player, event.getItemStack()))
			return;
		event.setCanceled(true);
		AvatarRenderState state = event.getPlayerState().avatarRenderState;
		if (state == null || state.isInvisible || player.isScoping())
			return;
		PoseStack pose = event.getPoseStack();
		boolean right = player.getMainArm() == HumanoidArm.RIGHT;
		AvatarRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(state);
		Identifier skin = state.skin.body().texturePath();
		pose.pushPose();
		moveToArm(pose, right ? 1.0F : -1.0F, event.getSwingProgress(), event.getEquipProgress());
		if (right)
			renderer.submitRightHand(pose, event.getSubmitNodeCollector(), event.getPackedLight(), skin, state.showRightSleeve);
		else
			renderer.submitLeftHand(pose, event.getSubmitNodeCollector(), event.getPackedLight(), skin, state.showLeftSleeve);
		pose.popPose();
	}

	private static void moveToArm(PoseStack pose, float side, float swing, float equip) {
		float root = Mth.sqrt(swing);
		float turn = Mth.sin(root * Mth.PI);
		pose.translate(side * (-0.3F * turn + 0.64F), 0.4F * Mth.sin(root * Mth.TWO_PI) - 0.6F - 0.6F * equip, -0.4F * Mth.sin(swing * Mth.PI) - 0.72F);
		pose.rotateDegrees(Axis.YP, side * 45.0F);
		pose.rotateDegrees(Axis.YP, side * turn * 70.0F);
		pose.rotateDegrees(Axis.ZP, side * Mth.sin(swing * swing * Mth.PI) * -20.0F);
		pose.translate(side * -1.0F, 3.6F, 3.5F);
		pose.rotateDegrees(Axis.ZP, side * 120.0F);
		pose.rotateDegrees(Axis.XP, 200.0F);
		pose.rotateDegrees(Axis.YP, side * -135.0F);
		pose.translate(side * 5.6F, 0.0F, 0.0F);
	}

	static void onExtract(LivingEntity holder, AvatarRenderState state) {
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
