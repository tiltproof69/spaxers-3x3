package com.marvvinekk.spaxers.area;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.container.PlayerContainer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.matrix.MatrixStack;

public class WhirlwindRenderer extends EntityRenderer<WhirlwindEntity> {
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ItemRenderer items;

	public WhirlwindRenderer(EntityRendererManager manager) {
		super(manager);
		this.items = Minecraft.getInstance().getItemRenderer();
	}

	@Override
	public void render(WhirlwindEntity axe, float yaw, float partialTick, MatrixStack poseStack, IRenderTypeBuffer buffers, int packedLight) {
		Vector3d direction = axe.offset();
		Vector3d at = direction.scale(axe.progress(partialTick));
		int light = WorldRenderer.getCombinedLight(axe.world, new BlockPos(axe.getPositionVec().add(at)));
		poseStack.push();
		poseStack.translate(at.x, at.y, at.z);
		poseStack.rotate(Vector3f.YP.rotationDegrees((float) Math.toDegrees(MathHelper.atan2(direction.x, direction.z))));
		poseStack.rotate(Vector3f.XP.rotationDegrees((axe.ticksExisted + partialTick) * 48.0F));
		poseStack.scale(1.25F, 1.25F, 1.25F);
		this.items.renderItem(axe.item(), ItemCameraTransforms.TransformType.FIXED, axe.blazing() ? FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY, poseStack, buffers);
		poseStack.pop();
		super.render(axe, yaw, partialTick, poseStack, buffers, packedLight);
	}

	@Override
	public ResourceLocation getEntityTexture(WhirlwindEntity axe) {
		return PlayerContainer.LOCATION_BLOCKS_TEXTURE;
	}
}
