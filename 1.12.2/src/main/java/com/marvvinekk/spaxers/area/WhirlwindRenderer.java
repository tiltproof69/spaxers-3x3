package com.marvvinekk.spaxers.area;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.Minecraft;

public class WhirlwindRenderer extends Render<WhirlwindEntity> {
	public WhirlwindRenderer(RenderManager manager) {
		super(manager);
	}

	@Override
	public void doRender(WhirlwindEntity axe, double x, double y, double z, float yaw, float partialTicks) {
		Vec3d direction = axe.offset();
		Vec3d at = direction.scale(axe.progress(partialTicks));
		int light = axe.blazing() ? 0xF000F0 : axe.world.getCombinedLight(new BlockPos(axe.getPositionVector().add(at)), 0);
		GlStateManager.pushMatrix();
		GlStateManager.translate(x + at.x, y + at.y, z + at.z);
		GlStateManager.rotate((float) Math.toDegrees(MathHelper.atan2(direction.x, direction.z)), 0.0F, 1.0F, 0.0F);
		GlStateManager.rotate((axe.ticksExisted + partialTicks) * 48.0F, 1.0F, 0.0F, 0.0F);
		GlStateManager.scale(1.25F, 1.25F, 1.25F);
		GlStateManager.enableRescaleNormal();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
		this.bindEntityTexture(axe);
		Minecraft.getMinecraft().getRenderItem().renderItem(axe.item(), ItemCameraTransforms.TransformType.FIXED);
		GlStateManager.disableRescaleNormal();
		GlStateManager.popMatrix();
		super.doRender(axe, x, y, z, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(WhirlwindEntity axe) {
		return TextureMap.LOCATION_BLOCKS_TEXTURE;
	}
}
