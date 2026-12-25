package com.marvvinekk.spaxers.area;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.BufferBuilder;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

@SideOnly(Side.CLIENT)
public class SpaxerBoltRenderer extends Render<SpaxerBoltEntity> {
	private static final float[][] BLUE = { { 4.5F, 0.22F, 0.42F, 1.0F, 0.35F }, { 2.0F, 0.5F, 0.76F, 1.0F, 0.65F }, { 0.6F, 1.0F, 1.0F, 1.0F, 1.0F } };
	private static final float[][] CRIMSON = { { 5.0F, 1.0F, 0.06F, 0.02F, 0.4F }, { 2.2F, 1.0F, 0.3F, 0.1F, 0.7F }, { 0.65F, 1.0F, 0.92F, 0.82F, 1.0F } };

	public SpaxerBoltRenderer(RenderManager manager) {
		super(manager);
	}

	@Override
	public boolean shouldRender(SpaxerBoltEntity bolt, ICamera camera, double x, double y, double z) {
		return true;
	}

	@Nullable
	@Override
	protected ResourceLocation getEntityTexture(SpaxerBoltEntity bolt) {
		return null;
	}

	@Override
	public void doRender(SpaxerBoltEntity bolt, double x, double y, double z, float yaw, float partialTicks) {
		int age = bolt.ticksExisted;
		if (age > SpaxerBoltEntity.LIFETIME || age == 3 || age == 6)
			return;
		float fade = Math.max(0.0F, 1.0F - Math.max(0.0F, age + partialTicks - 2.0F) / (SpaxerBoltEntity.LIFETIME - 1.0F));
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, z);
		GlStateManager.disableTexture2D();
		GlStateManager.disableLighting();
		GlStateManager.disableCull();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
		GlStateManager.depthMask(false);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		draw(buffer, bolt.offset(), bolt.crimson(), bolt.getEntityId() * 7919L + age / 2, fade, new Vec3d(-x, -y, -z));
		tessellator.draw();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.depthMask(true);
		GlStateManager.disableBlend();
		GlStateManager.enableCull();
		GlStateManager.enableLighting();
		GlStateManager.enableTexture2D();
		GlStateManager.popMatrix();
	}

	static void draw(BufferBuilder consumer, Vec3d end, boolean crimson, long seed, float fade, Vec3d camera) {
		Random random = new Random(seed);
		float[][] layers = crimson ? CRIMSON : BLUE;
		float width = crimson ? 0.12F : 0.075F;
		double roughness = crimson ? 0.09D : 0.15D;
		List<Vec3d> main = path(Vec3d.ZERO, end, random, roughness, 6);
		strand(consumer, main, width, layers, fade, camera);
		strand(consumer, path(Vec3d.ZERO, end, random, roughness * 1.3D, 6), width * 0.55F, layers, fade * 0.5F, camera);
		int branches = crimson ? 9 : 6;
		double length = end.lengthVector();
		for (int i = 0; i < branches; i++) {
			List<Vec3d> branch = branch(main, end, random, length * (0.12D + random.nextDouble() * 0.22D));
			strand(consumer, branch, width * 0.5F, layers, fade * 0.75F, camera);
			if (random.nextBoolean())
				strand(consumer, branch(branch, branch.get(branch.size() - 1), random, length * 0.08D), width * 0.3F, layers, fade * 0.6F, camera);
		}
	}

	private static List<Vec3d> branch(List<Vec3d> parent, Vec3d target, Random random, double length) {
		Vec3d from = parent.get(1 + random.nextInt(parent.size() - 2));
		Vec3d dir = target.subtract(from).normalize().addVector((random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D).normalize();
		return path(from, from.add(dir.scale(length)), random, 0.22D, 4);
	}

	private static List<Vec3d> path(Vec3d a, Vec3d b, Random random, double roughness, int passes) {
		List<Vec3d> points = new ArrayList<>(Arrays.asList(a, b));
		double spread = a.distanceTo(b) * roughness;
		for (int pass = 0; pass < passes; pass++) {
			List<Vec3d> next = new ArrayList<>(points.size() * 2);
			for (int i = 0; i < points.size() - 1; i++) {
				Vec3d p = points.get(i);
				Vec3d q = points.get(i + 1);
				Vec3d axis = q.subtract(p);
				Vec3d u = perpendicular(axis);
				Vec3d v = axis.crossProduct(u).normalize();
				double angle = random.nextDouble() * Math.PI * 2.0D;
				double push = (random.nextDouble() - 0.5D) * 2.0D * spread;
				next.add(p);
				next.add(p.add(q).scale(0.5D).add(u.scale(Math.cos(angle) * push)).add(v.scale(Math.sin(angle) * push)));
			}
			next.add(points.get(points.size() - 1));
			points = next;
			spread *= 0.5D;
		}
		return points;
	}

	private static void strand(BufferBuilder consumer, List<Vec3d> points, float width, float[][] layers, float fade, Vec3d camera) {
		for (float[] layer : layers)
			for (int i = 0; i < points.size() - 1; i++)
				ribbon(consumer, points.get(i), points.get(i + 1), width * layer[0], layer[1], layer[2], layer[3], layer[4] * fade, camera);
	}

	private static void ribbon(BufferBuilder c, Vec3d a, Vec3d b, float width, float r, float g, float bl, float alpha, Vec3d camera) {
		Vec3d axis = b.subtract(a);
		Vec3d side = axis.crossProduct(camera.subtract(a.add(b).scale(0.5D)));
		side = (side.lengthSquared() < 1.0E-8D ? perpendicular(axis) : side.normalize()).scale(width);
		vertex(c, a.add(side), r, g, bl, 0.0F);
		vertex(c, b.add(side), r, g, bl, 0.0F);
		vertex(c, b, r, g, bl, alpha);
		vertex(c, a, r, g, bl, alpha);
		vertex(c, a, r, g, bl, alpha);
		vertex(c, b, r, g, bl, alpha);
		vertex(c, b.subtract(side), r, g, bl, 0.0F);
		vertex(c, a.subtract(side), r, g, bl, 0.0F);
	}

	private static void vertex(BufferBuilder c, Vec3d p, float r, float g, float b, float a) {
		c.pos(p.x, p.y, p.z).color(r, g, b, a).endVertex();
	}

	private static Vec3d perpendicular(Vec3d axis) {
		Vec3d n = axis.normalize();
		Vec3d helper = Math.abs(n.y) > 0.9D ? new Vec3d(1.0D, 0.0D, 0.0D) : new Vec3d(0.0D, 1.0D, 0.0D);
		return n.crossProduct(helper).normalize();
	}
}
