package com.marvvinekk.spaxers.area;

import com.google.common.collect.ImmutableList;
import net.minecraft.util.math.vector.Matrix4f;


import net.minecraft.util.math.vector.Vector3d;
import java.util.Random;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

public class SpaxerBoltRenderer extends EntityRenderer<SpaxerBoltEntity> {
	private static final float[][] BLUE = { { 4.5F, 0.22F, 0.42F, 1.0F, 0.35F }, { 2.0F, 0.5F, 0.76F, 1.0F, 0.65F }, { 0.6F, 1.0F, 1.0F, 1.0F, 1.0F } };
	private static final float[][] CRIMSON = { { 5.0F, 1.0F, 0.06F, 0.02F, 0.4F }, { 2.2F, 1.0F, 0.3F, 0.1F, 0.7F }, { 0.65F, 1.0F, 0.92F, 0.82F, 1.0F } };

	public SpaxerBoltRenderer(EntityRendererManager manager) {
		super(manager);
	}

	@Override
	public boolean shouldRender(SpaxerBoltEntity bolt, ClippingHelper frustum, double x, double y, double z) {
		return true;
	}

	@Override
	public ResourceLocation getEntityTexture(SpaxerBoltEntity bolt) {
		return AtlasTexture.LOCATION_BLOCKS_TEXTURE;
	}

	@Override
	public void render(SpaxerBoltEntity bolt, float yaw, float partialTick, MatrixStack poseStack, IRenderTypeBuffer buffers, int light) {
		int age = bolt.ticksExisted;
		if (age > SpaxerBoltEntity.LIFETIME || age == 3 || age == 6)
			return;
		float fade = Math.max(0.0F, 1.0F - Math.max(0.0F, age + partialTick - 2.0F) / (SpaxerBoltEntity.LIFETIME - 1.0F));
		Vector3d camera = this.renderManager.info.getProjectedView().subtract(bolt.getPositionVec());
		draw(poseStack.getLast().getMatrix(), buffers.getBuffer(RenderType.getLightning()), bolt.offset(), bolt.crimson(), bolt.getEntityId() * 7919L + age / 2, fade, camera);
	}

	static void draw(Matrix4f matrix, IVertexBuilder consumer, Vector3d end, boolean crimson, long seed, float fade, Vector3d camera) {
		Random random = new Random(seed);
		float[][] layers = crimson ? CRIMSON : BLUE;
		float width = crimson ? 0.12F : 0.075F;
		double roughness = crimson ? 0.09D : 0.15D;
		List<Vector3d> main = path(Vector3d.ZERO, end, random, roughness, 6);
		strand(consumer, matrix, main, width, layers, fade, camera);
		strand(consumer, matrix, path(Vector3d.ZERO, end, random, roughness * 1.3D, 6), width * 0.55F, layers, fade * 0.5F, camera);
		int branches = crimson ? 9 : 6;
		double length = end.length();
		for (int i = 0; i < branches; i++) {
			List<Vector3d> branch = branch(main, end, random, length * (0.12D + random.nextDouble() * 0.22D));
			strand(consumer, matrix, branch, width * 0.5F, layers, fade * 0.75F, camera);
			if (random.nextBoolean())
				strand(consumer, matrix, branch(branch, branch.get(branch.size() - 1), random, length * 0.08D), width * 0.3F, layers, fade * 0.6F, camera);
		}
	}

	private static List<Vector3d> branch(List<Vector3d> parent, Vector3d target, Random random, double length) {
		Vector3d from = parent.get(1 + random.nextInt(parent.size() - 2));
		Vector3d dir = target.subtract(from).normalize().add((random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D).normalize();
		return path(from, from.add(dir.scale(length)), random, 0.22D, 4);
	}

	private static List<Vector3d> path(Vector3d a, Vector3d b, Random random, double roughness, int passes) {
		List<Vector3d> points = new ArrayList<>(ImmutableList.of(a, b));
		double spread = a.distanceTo(b) * roughness;
		for (int pass = 0; pass < passes; pass++) {
			List<Vector3d> next = new ArrayList<>(points.size() * 2);
			for (int i = 0; i < points.size() - 1; i++) {
				Vector3d p = points.get(i);
				Vector3d q = points.get(i + 1);
				Vector3d axis = q.subtract(p);
				Vector3d u = perpendicular(axis);
				Vector3d v = axis.crossProduct(u).normalize();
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

	private static void strand(IVertexBuilder consumer, Matrix4f matrix, List<Vector3d> points, float width, float[][] layers, float fade, Vector3d camera) {
		for (float[] layer : layers)
			for (int i = 0; i < points.size() - 1; i++)
				ribbon(consumer, matrix, points.get(i), points.get(i + 1), width * layer[0], layer[1], layer[2], layer[3], layer[4] * fade, camera);
	}

	private static void ribbon(IVertexBuilder c, Matrix4f m, Vector3d a, Vector3d b, float width, float r, float g, float bl, float alpha, Vector3d camera) {
		Vector3d axis = b.subtract(a);
		Vector3d side = axis.crossProduct(camera.subtract(a.add(b).scale(0.5D)));
		side = (side.lengthSquared() < 1.0E-8D ? perpendicular(axis) : side.normalize()).scale(width);
		vertex(c, m, a.add(side), r, g, bl, 0.0F);
		vertex(c, m, b.add(side), r, g, bl, 0.0F);
		vertex(c, m, b, r, g, bl, alpha);
		vertex(c, m, a, r, g, bl, alpha);
		vertex(c, m, a, r, g, bl, alpha);
		vertex(c, m, b, r, g, bl, alpha);
		vertex(c, m, b.subtract(side), r, g, bl, 0.0F);
		vertex(c, m, a.subtract(side), r, g, bl, 0.0F);
	}

	private static void vertex(IVertexBuilder c, Matrix4f m, Vector3d p, float r, float g, float b, float a) {
		c.pos(m, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).endVertex();
	}

	private static Vector3d perpendicular(Vector3d axis) {
		Vector3d n = axis.normalize();
		Vector3d helper = Math.abs(n.y) > 0.9D ? new Vector3d(1.0D, 0.0D, 0.0D) : new Vector3d(0.0D, 1.0D, 0.0D);
		return n.crossProduct(helper).normalize();
	}
}
