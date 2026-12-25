package com.marvvinekk.spaxers.area;

import net.minecraft.world.level.LightLayer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

public class WhirlwindRenderer extends EntityRenderer<WhirlwindEntity, WhirlwindRenderer.State> {
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ItemModelResolver items;

	public static class State extends EntityRenderState {
		final ItemStackRenderState item = new ItemStackRenderState();
		Vec3 at = Vec3.ZERO;
		float yaw;
		float spin;
		int glow;
	}

	public WhirlwindRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.items = context.getItemModelResolver();
	}

	@Override
	protected AABB getBoundingBoxForCulling(WhirlwindEntity axe, float partialTicks) {
		return axe.cullingBox();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WhirlwindEntity axe, State state, float partialTick) {
		super.extractRenderState(axe, state, partialTick);
		Vec3 direction = axe.offset();
		state.at = direction.scale(axe.progress(partialTick));
		state.yaw = (float) (Mth.atan2(direction.x, direction.z) * Mth.RAD_TO_DEG);
		state.spin = (axe.tickCount + partialTick) * 48.0F;
		BlockPos lit = BlockPos.containing(axe.position().add(state.at));
		state.glow = axe.blazing() ? FULL_BRIGHT : LightCoordsUtil.pack(axe.level().getBrightness(LightLayer.BLOCK, lit), axe.level().getBrightness(LightLayer.SKY, lit));
		this.items.updateForNonLiving(state.item, axe.item(), ItemDisplayContext.FIXED, axe);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(state.at.x, state.at.y, state.at.z);
		poseStack.rotate(Axis.YP.rotationDegrees(state.yaw));
		poseStack.rotate(Axis.XP.rotationDegrees(state.spin));
		poseStack.scale(1.25F, 1.25F, 1.25F);
		state.item.submit(poseStack, collector, state.glow, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}
}
