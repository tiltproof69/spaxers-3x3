package com.marvvinekk.spaxers.area;

import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;

import com.mojang.math.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;

public class WhirlwindRenderer extends EntityRenderer<WhirlwindEntity> {
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ItemRenderer items;

	public WhirlwindRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.items = context.getItemRenderer();
	}

	@Override
	public void render(WhirlwindEntity axe, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
		Vec3 direction = axe.offset();
		Vec3 at = direction.scale(axe.progress(partialTick));
		int light = LevelRenderer.getLightColor(axe.level, new BlockPos(axe.position().add(at)));
		poseStack.pushPose();
		poseStack.translate(at.x, at.y, at.z);
		poseStack.mulPose(Vector3f.YP.rotationDegrees((float) (Mth.atan2(direction.x, direction.z) * Mth.RAD_TO_DEG)));
		poseStack.mulPose(Vector3f.XP.rotationDegrees((axe.tickCount + partialTick) * 48.0F));
		poseStack.scale(1.25F, 1.25F, 1.25F);
		this.items.renderStatic(axe.item(), ItemTransforms.TransformType.FIXED, axe.blazing() ? FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY, poseStack, buffers, axe.getId());
		poseStack.popPose();
		super.render(axe, yaw, partialTick, poseStack, buffers, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(WhirlwindEntity axe) {
		return InventoryMenu.BLOCK_ATLAS;
	}
}
