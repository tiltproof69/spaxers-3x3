package com.marvvinekk.spaxers.area;

import org.joml.Matrix4fc;


import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

public class SpaxerBoltRenderer extends EntityRenderer<SpaxerBoltEntity, SpaxerBoltRenderer.State> {
	private static final float[][] BLUE = { { 4.5F, 0.22F, 0.42F, 1.0F, 0.35F }, { 2.0F, 0.5F, 0.76F, 1.0F, 0.65F }, { 0.6F, 1.0F, 1.0F, 1.0F, 1.0F } };
	private static final float[][] CRIMSON = { { 5.0F, 1.0F, 0.06F, 0.02F, 0.4F }, { 2.2F, 1.0F, 0.3F, 0.1F, 0.7F }, { 0.65F, 1.0F, 0.92F, 0.82F, 1.0F } };

	public static class State extends EntityRenderState {
		Vec3 offset = Vec3.ZERO;
		boolean crimson;
		int age;
		int id;
	}

	public SpaxerBoltRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SpaxerBoltEntity bolt, State state, float partialTick) {
		super.extractRenderState(bolt, state, partialTick);
		state.offset = bolt.offset();
		state.crimson = bolt.crimson();
		state.age = bolt.tickCount;
		state.id = bolt.getId();
	}

	@Override
	public boolean shouldRender(SpaxerBoltEntity bolt, Frustum frustum, double x, double y, double z, float partialTick) {
		return true;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		int age = state.age;
		if (age > SpaxerBoltEntity.LIFETIME || age == 3 || age == 6)
			return;
		float fade = Math.max(0.0F, 1.0F - Math.max(0.0F, age - 2.0F) / (SpaxerBoltEntity.LIFETIME - 1.0F));
		Vec3 eye = camera.pos.subtract(state.x, state.y, state.z);
		Vec3 end = state.offset;
		boolean crimson = state.crimson;
		long seed = state.id * 7919L + age / 2;
		collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> draw(pose.pose(), buffer, end, crimson, seed, fade, eye));
	}

	static void draw(Matrix4fc matrix, VertexConsumer consumer, Vec3 end, boolean crimson, long seed, float fade, Vec3 camera) {
		RandomSource random = RandomSource.create(seed);
		float[][] layers = crimson ? CRIMSON : BLUE;
		float width = crimson ? 0.12F : 0.075F;
		double roughness = crimson ? 0.09D : 0.15D;
		List<Vec3> main = path(Vec3.ZERO, end, random, roughness, 6);
		strand(consumer, matrix, main, width, layers, fade, camera);
		strand(consumer, matrix, path(Vec3.ZERO, end, random, roughness * 1.3D, 6), width * 0.55F, layers, fade * 0.5F, camera);
		int branches = crimson ? 9 : 6;
		double length = end.length();
		for (int i = 0; i < branches; i++) {
			List<Vec3> branch = branch(main, end, random, length * (0.12D + random.nextDouble() * 0.22D));
			strand(consumer, matrix, branch, width * 0.5F, layers, fade * 0.75F, camera);
			if (random.nextBoolean())
				strand(consumer, matrix, branch(branch, branch.get(branch.size() - 1), random, length * 0.08D), width * 0.3F, layers, fade * 0.6F, camera);
		}
	}

	private static List<Vec3> branch(List<Vec3> parent, Vec3 target, RandomSource random, double length) {
		Vec3 from = parent.get(1 + random.nextInt(parent.size() - 2));
		Vec3 dir = target.subtract(from).normalize().add((random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D, (random.nextDouble() - 0.5D) * 1.4D).normalize();
		return path(from, from.add(dir.scale(length)), random, 0.22D, 4);
	}

	private static List<Vec3> path(Vec3 a, Vec3 b, RandomSource random, double roughness, int passes) {
		List<Vec3> points = new ArrayList<>(List.of(a, b));
		double spread = a.distanceTo(b) * roughness;
		for (int pass = 0; pass < passes; pass++) {
			List<Vec3> next = new ArrayList<>(points.size() * 2);
			for (int i = 0; i < points.size() - 1; i++) {
				Vec3 p = points.get(i);
				Vec3 q = points.get(i + 1);
				Vec3 axis = q.subtract(p);
				Vec3 u = perpendicular(axis);
				Vec3 v = axis.cross(u).normalize();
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

	private static void strand(VertexConsumer consumer, Matrix4fc matrix, List<Vec3> points, float width, float[][] layers, float fade, Vec3 camera) {
		for (float[] layer : layers)
			for (int i = 0; i < points.size() - 1; i++)
				ribbon(consumer, matrix, points.get(i), points.get(i + 1), width * layer[0], layer[1], layer[2], layer[3], layer[4] * fade, camera);
	}

	private static void ribbon(VertexConsumer c, Matrix4fc m, Vec3 a, Vec3 b, float width, float r, float g, float bl, float alpha, Vec3 camera) {
		Vec3 axis = b.subtract(a);
		Vec3 side = axis.cross(camera.subtract(a.add(b).scale(0.5D)));
		side = (side.lengthSqr() < 1.0E-8D ? perpendicular(axis) : side.normalize()).scale(width);
		vertex(c, m, a.add(side), r, g, bl, 0.0F);
		vertex(c, m, b.add(side), r, g, bl, 0.0F);
		vertex(c, m, b, r, g, bl, alpha);
		vertex(c, m, a, r, g, bl, alpha);
		vertex(c, m, a, r, g, bl, alpha);
		vertex(c, m, b, r, g, bl, alpha);
		vertex(c, m, b.subtract(side), r, g, bl, 0.0F);
		vertex(c, m, a.subtract(side), r, g, bl, 0.0F);
	}

	private static void vertex(VertexConsumer c, Matrix4fc m, Vec3 p, float r, float g, float b, float a) {
		c.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
	}

	private static Vec3 perpendicular(Vec3 axis) {
		Vec3 n = axis.normalize();
		Vec3 helper = Math.abs(n.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
		return n.cross(helper).normalize();
	}
}
