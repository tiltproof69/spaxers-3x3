package com.marvvinekk.spaxers.area;

import org.joml.Matrix4f;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Minecraft;

import java.util.Set;
import java.util.HashSet;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

import com.marvvinekk.spaxers.item.SpaxerItem;

@Environment(EnvType.CLIENT)
public final class AreaPreviewClient {
	private static final float[] FILL = { 0.16F, 0.47F, 0.96F, 0.14F };
	private static final float[] GRID = { 0.47F, 0.78F, 1.0F, 0.6F };
	private static final float[] FRAME = { 0.82F, 0.93F, 1.0F, 0.95F };
	private static final float[] ORIGIN = { 1.0F, 1.0F, 1.0F, 1.0F };
	private static boolean initialised;
	private static boolean useHeld;

	private AreaPreviewClient() {
	}

	public static void init() {
		if (initialised)
			return;
		initialised = true;
		WorldRenderEvents.BLOCK_OUTLINE.register(AreaPreviewClient::onBlockOutline);
		UseItemCallback.EVENT.register(AreaPreviewClient::onUseItem);
		ClientTickEvents.START_CLIENT_TICK.register(minecraft -> {
			if (minecraft.player != null)
				SpaxerBalance.update(minecraft.player);
		});
		ClientTickEvents.END_CLIENT_TICK.register(AreaPreviewClient::radianceGlow);
	}

	private static boolean onBlockOutline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext outline) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		PoseStack poseStack = context.matrixStack();
		MultiBufferSource buffers = context.consumers();
		if (player == null || level == null || poseStack == null || buffers == null || !isEnabled() || player.isShiftKeyDown() || player.isCreative() || player.isSpectator())
			return true;
		ItemStack tool = player.getMainHandItem();
		if (!SpaxerArea.isSpaxer(tool) || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
			return true;
		BlockPos origin = outline.blockPos();
		BlockState originState = outline.blockState();
		if (!SpaxerArea.canStartArea(level, origin, originState))
			return true;
		Direction face = hit.getDirection();
		Set<BlockPos> area = SpaxerArea.area(level, player, origin, originState, face, tool);
		if (area.isEmpty() && !SpaxerConfig.AREA.get())
			return true;
		drawBlueprint(poseStack, buffers, new Vec3(outline.cameraX(), outline.cameraY(), outline.cameraZ()), level, player, origin, face, tool, area);
		return false;
	}

	private static void drawBlueprint(PoseStack poseStack, MultiBufferSource buffers, Vec3 camera, ClientLevel level, Player player, BlockPos origin, Direction face, ItemStack tool, Set<BlockPos> area) {
		Set<BlockPos> all = new HashSet<>(area);
		all.add(origin);
		Matrix4f matrix = poseStack.last().pose();
		VertexConsumer fill = buffers.getBuffer(SpaxerRenderTypes.FILL);
		for (BlockPos pos : all) {
			AABB box = bounds(level, player, pos).inflate(0.003D).move(-camera.x, -camera.y, -camera.z);
			for (Direction side : Direction.values())
				if (!all.contains(pos.relative(side)))
					face(fill, matrix, box, side, FILL);
		}
		VertexConsumer lines = buffers.getBuffer(RenderType.lines());
		for (BlockPos pos : area)
			edges(poseStack, lines, bounds(level, player, pos).inflate(0.005D), camera, GRID);
		if (SpaxerConfig.AREA.get()) {
			AABB frame = new AABB(origin);
			for (BlockPos pos : SpaxerArea.box(origin, face, tool))
				frame = frame.minmax(new AABB(pos));
			edges(poseStack, lines, frame.inflate(0.012D), camera, FRAME);
		}
		edges(poseStack, lines, bounds(level, player, origin).inflate(0.008D), camera, ORIGIN);
	}

	private static AABB bounds(ClientLevel level, Player player, BlockPos pos) {
		VoxelShape shape = level.getBlockState(pos).getShape(level, pos, CollisionContext.of(player));
		return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
	}

	private static void edges(PoseStack poseStack, VertexConsumer lines, AABB box, Vec3 camera, float[] c) {
		LevelRenderer.renderLineBox(poseStack, lines, box.move(-camera.x, -camera.y, -camera.z), c[0], c[1], c[2], c[3]);
	}

	private static void face(VertexConsumer c, Matrix4f m, AABB b, Direction side, float[] k) {
		float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
		switch (side) {
			case DOWN -> quad(c, m, k, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
			case UP -> quad(c, m, k, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
			case NORTH -> quad(c, m, k, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
			case SOUTH -> quad(c, m, k, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
			case WEST -> quad(c, m, k, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
			case EAST -> quad(c, m, k, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
		}
	}

	private static void quad(VertexConsumer c, Matrix4f m, float[] k, float... p) {
		for (int i = 0; i < 12; i += 3)
			c.vertex(m, p[i], p[i + 1], p[i + 2]).color(k[0], k[1], k[2], k[3]).endVertex();
	}

	private static InteractionResultHolder<ItemStack> onUseItem(Player player, Level level, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND || !SpaxerArea.isSpaxer(stack))
			return InteractionResultHolder.pass(stack);
		if (player.getCooldowns().isOnCooldown(stack.getItem()))
			return InteractionResultHolder.pass(stack);
		String power = Powers.aimed(player, stack);
		if (power != null)
			return Powers.ready(player, stack, power) ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
		if (Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && SpaxerItem.worksOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)))
			return InteractionResultHolder.pass(stack);
		if (!player.getOffhandItem().isEmpty() && !player.isShiftKeyDown())
			return InteractionResultHolder.pass(stack);
		if (useHeld)
			return InteractionResultHolder.consume(stack);
		boolean on = PreviewSettings.toggle();
		playChime(on);
		player.displayClientMessage(Component.translatable(on ? "spaxers.area_preview.on" : "spaxers.area_preview.off"), true);
		return InteractionResultHolder.success(stack);
	}

	private static void radianceGlow(Minecraft minecraft) {
		useHeld = minecraft.options.keyUse.isDown();
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.isPaused() || level.getGameTime() % 3 != 0)
			return;
		for (Player player : level.players()) {
			boolean main = Radiance.hasIt(player.getMainHandItem());
			if (!main && !Radiance.hasIt(player.getOffhandItem()))
				continue;
			if (player == minecraft.player && minecraft.options.getCameraType().isFirstPerson())
				continue;
			HumanoidArm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
			float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
			double side = arm == HumanoidArm.RIGHT ? 1.0D : -1.0D;
			double x = player.getX() - Mth.sin(yaw) * 0.3D - Mth.cos(yaw) * 0.38D * side;
			double z = player.getZ() + Mth.cos(yaw) * 0.3D - Mth.sin(yaw) * 0.38D * side;
			level.addParticle(ParticleTypes.SMALL_FLAME, x + (level.random.nextDouble() - 0.5D) * 0.12D, player.getY() + 1.15D, z + (level.random.nextDouble() - 0.5D) * 0.12D, 0.0D, 0.012D, 0.0D);
		}
	}

	private static void playChime(boolean on) {
		SoundEvent chime = SoundEvents.NOTE_BLOCK_CHIME.value();
		SoundManager sounds = Minecraft.getInstance().getSoundManager();
		sounds.play(SimpleSoundInstance.forUI(chime, on ? 1.26F : 1.0F, 0.5F));
		sounds.play(SimpleSoundInstance.forUI(chime, on ? 1.5F : 0.84F, 0.4F));
	}

	public static boolean isEnabled() {
		return PreviewSettings.enabled();
	}
}
