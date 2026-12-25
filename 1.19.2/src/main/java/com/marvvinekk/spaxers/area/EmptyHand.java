package com.marvvinekk.spaxers.area;

import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;

import javax.annotation.Nullable;

import java.util.List;

import com.mojang.math.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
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
		pose.pushPose();
		moveToArm(pose, right ? 1.0F : -1.0F, event.getSwingProgress(), event.getEquipProgress());
		PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
		if (right)
			renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
		else
			renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
		pose.popPose();
	}

	private static void moveToArm(PoseStack pose, float side, float swing, float equip) {
		float root = Mth.sqrt(swing);
		float turn = Mth.sin(root * Mth.PI);
		pose.translate(side * (-0.3F * turn + 0.64F), 0.4F * Mth.sin(root * Mth.TWO_PI) - 0.6F - 0.6F * equip, -0.4F * Mth.sin(swing * Mth.PI) - 0.72F);
		pose.mulPose(Vector3f.YP.rotationDegrees(side * 45.0F));
		pose.mulPose(Vector3f.YP.rotationDegrees(side * turn * 70.0F));
		pose.mulPose(Vector3f.ZP.rotationDegrees(side * Mth.sin(swing * swing * Mth.PI) * -20.0F));
		pose.translate(side * -1.0F, 3.6F, 3.5F);
		pose.mulPose(Vector3f.ZP.rotationDegrees(side * 120.0F));
		pose.mulPose(Vector3f.XP.rotationDegrees(200.0F));
		pose.mulPose(Vector3f.YP.rotationDegrees(side * -135.0F));
		pose.translate(side * 5.6F, 0.0F, 0.0F);
	}

	@SubscribeEvent
	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		if (!WhirlwindEntity.isAway(event.getEntity(), event.getEntity().getMainHandItem()))
			return;
		if (event.getEntity().getMainArm() == HumanoidArm.RIGHT)
			event.getRenderer().getModel().rightArmPose = HumanoidModel.ArmPose.EMPTY;
		else
			event.getRenderer().getModel().leftArmPose = HumanoidModel.ArmPose.EMPTY;
	}

	static BakedModel wrap(BakedModel model) {
		return new HeldModel(model);
	}

	private static final class HeldModel extends BakedModelWrapper<BakedModel> {
		private final ItemOverrides overrides = new ItemOverrides() {
			@Override
			public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder, int seed) {
				BakedModel found = originalModel.getOverrides().resolve(originalModel, stack, level, holder, seed);
				return found != null && holder != null && stack == holder.getMainHandItem() && WhirlwindEntity.isAway(holder, stack) ? new AwayModel(found) : found;
			}
		};

		HeldModel(BakedModel model) {
			super(model);
		}

		@Override
		public ItemOverrides getOverrides() {
			return overrides;
		}
	}

	private static final class AwayModel extends BakedModelWrapper<BakedModel> {
		AwayModel(BakedModel model) {
			super(model);
		}

		@Override
		public BakedModel applyTransform(ItemTransforms.TransformType context, PoseStack pose, boolean left) {
			boolean third = context == ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND || context == ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND;
			return third || context.firstPerson() ? new NoModel(originalModel) : originalModel.applyTransform(context, pose, left);
		}
	}

	private static final class NoModel extends BakedModelWrapper<BakedModel> {
		NoModel(BakedModel model) {
			super(model);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
			return List.of();
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
			return List.of();
		}

		@Override
		public boolean isCustomRenderer() {
			return false;
		}

		@Override
		public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
			return List.of();
		}
	}
}
