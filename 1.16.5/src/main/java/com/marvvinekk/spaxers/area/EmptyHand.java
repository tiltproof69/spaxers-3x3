package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.HandSide;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.renderer.model.ItemOverrideList;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;
import java.util.Collections;

import com.mojang.blaze3d.matrix.MatrixStack;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
public final class EmptyHand {
	private static final float PI = (float) Math.PI;
	private static final float TWO_PI = PI * 2.0F;

	private EmptyHand() {
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onRenderHand(RenderHandEvent event) {
		ClientPlayerEntity player = Minecraft.getInstance().player;
		if (player == null || event.getHand() != Hand.MAIN_HAND || !WhirlwindEntity.isAway(player, event.getItemStack()))
			return;
		event.setCanceled(true);
		if (player.isInvisible())
			return;
		MatrixStack pose = event.getMatrixStack();
		boolean right = player.getPrimaryHand() == HandSide.RIGHT;
		pose.push();
		moveToArm(pose, right ? 1.0F : -1.0F, event.getSwingProgress(), event.getEquipProgress());
		PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getRenderManager().getRenderer(player);
		if (right)
			renderer.renderRightArm(pose, event.getBuffers(), event.getLight(), player);
		else
			renderer.renderLeftArm(pose, event.getBuffers(), event.getLight(), player);
		pose.pop();
	}

	private static void moveToArm(MatrixStack pose, float side, float swing, float equip) {
		float root = MathHelper.sqrt(swing);
		float turn = MathHelper.sin(root * PI);
		pose.translate(side * (-0.3F * turn + 0.64F), 0.4F * MathHelper.sin(root * TWO_PI) - 0.6F - 0.6F * equip, -0.4F * MathHelper.sin(swing * PI) - 0.72F);
		pose.rotate(Vector3f.YP.rotationDegrees(side * 45.0F));
		pose.rotate(Vector3f.YP.rotationDegrees(side * turn * 70.0F));
		pose.rotate(Vector3f.ZP.rotationDegrees(side * MathHelper.sin(swing * swing * PI) * -20.0F));
		pose.translate(side * -1.0F, 3.6F, 3.5F);
		pose.rotate(Vector3f.ZP.rotationDegrees(side * 120.0F));
		pose.rotate(Vector3f.XP.rotationDegrees(200.0F));
		pose.rotate(Vector3f.YP.rotationDegrees(side * -135.0F));
		pose.translate(side * 5.6F, 0.0F, 0.0F);
	}

	@SubscribeEvent
	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		if (!WhirlwindEntity.isAway(event.getPlayer(), event.getPlayer().getHeldItemMainhand()))
			return;
		if (event.getPlayer().getPrimaryHand() == HandSide.RIGHT)
			event.getRenderer().getEntityModel().rightArmPose = BipedModel.ArmPose.EMPTY;
		else
			event.getRenderer().getEntityModel().leftArmPose = BipedModel.ArmPose.EMPTY;
	}

	static IBakedModel wrap(IBakedModel model) {
		return new HeldModel(model);
	}

	private static final class HeldModel extends BakedModelWrapper<IBakedModel> {
		private final ItemOverrideList overrides = new ItemOverrideList() {
			@Override
			public IBakedModel getOverrideModel(IBakedModel model, ItemStack stack, @Nullable ClientWorld level, @Nullable LivingEntity holder) {
				IBakedModel found = originalModel.getOverrides().getOverrideModel(originalModel, stack, level, holder);
				return found != null && holder != null && stack == holder.getHeldItemMainhand() && WhirlwindEntity.isAway(holder, stack) ? new AwayModel(found) : found;
			}
		};

		HeldModel(IBakedModel model) {
			super(model);
		}

		@Override
		public ItemOverrideList getOverrides() {
			return overrides;
		}
	}

	private static final class AwayModel extends BakedModelWrapper<IBakedModel> {
		AwayModel(IBakedModel model) {
			super(model);
		}

		@Override
		public IBakedModel handlePerspective(ItemCameraTransforms.TransformType context, MatrixStack pose) {
			boolean third = context == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND || context == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND;
			return third || context.isFirstPerson() ? new NoModel(originalModel) : originalModel.handlePerspective(context, pose);
		}
	}

	private static final class NoModel extends BakedModelWrapper<IBakedModel> {
		NoModel(IBakedModel model) {
			super(model);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, Random random) {
			return Collections.emptyList();
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, Random random, IModelData data) {
			return Collections.emptyList();
		}

		@Override
		public boolean isBuiltInRenderer() {
			return false;
		}
	}
}
