package com.marvvinekk.spaxers.area;

import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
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
		if (player.isInvisible() || player.isScoping())
			return;
		PoseStack pose = event.getPoseStack();
		boolean right = player.getMainArm() == HumanoidArm.RIGHT;
		PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
		ResourceLocation skin = player.getSkin().texture();
		pose.pushPose();
		moveToArm(pose, right ? 1.0F : -1.0F, event.getSwingProgress(), event.getEquipProgress());
		if (right)
			renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), player);
		else
			renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), player);
		pose.popPose();
	}

	private static void moveToArm(PoseStack pose, float side, float swing, float equip) {
		float root = Mth.sqrt(swing);
		float turn = Mth.sin(root * Mth.PI);
		pose.translate(side * (-0.3F * turn + 0.64F), 0.4F * Mth.sin(root * Mth.TWO_PI) - 0.6F - 0.6F * equip, -0.4F * Mth.sin(swing * Mth.PI) - 0.72F);
		pose.mulPose(Axis.YP.rotationDegrees(side * 45.0F));
		pose.mulPose(Axis.YP.rotationDegrees(side * turn * 70.0F));
		pose.mulPose(Axis.ZP.rotationDegrees(side * Mth.sin(swing * swing * Mth.PI) * -20.0F));
		pose.translate(side * -1.0F, 3.6F, 3.5F);
		pose.mulPose(Axis.ZP.rotationDegrees(side * 120.0F));
		pose.mulPose(Axis.XP.rotationDegrees(200.0F));
		pose.mulPose(Axis.YP.rotationDegrees(side * -135.0F));
		pose.translate(side * 5.6F, 0.0F, 0.0F);
	}

	static void onExtract(LivingEntity holder, PlayerRenderState state) {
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
