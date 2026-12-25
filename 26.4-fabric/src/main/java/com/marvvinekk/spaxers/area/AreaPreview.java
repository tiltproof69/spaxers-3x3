package com.marvvinekk.spaxers.area;

import net.minecraft.core.Holder;
import org.joml.Matrix4fc;
import org.jetbrains.annotations.Nullable;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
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
import net.minecraft.world.InteractionResult;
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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Minecraft;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

import com.marvvinekk.spaxers.item.SpaxerItem;

@Environment(EnvType.CLIENT)
public final class AreaPreview {
	private static final float[] FILL = { 0.16F, 0.47F, 0.96F, 0.14F };
	private static final float[] GRID = { 0.47F, 0.78F, 1.0F, 0.6F };
	private static final float[] FRAME = { 0.82F, 0.93F, 1.0F, 0.95F };
	private static final float[] ORIGIN = { 1.0F, 1.0F, 1.0F, 1.0F };
	private static boolean useHeld;

	@Nullable
	private static Blueprint current;

	private AreaPreview() {
	}

	private record Blueprint(BlockPos pos, List<AABB> faceBoxes, List<Direction> faceSides, List<AABB> grid, AABB frame, AABB origin) {
		void draw(PoseStack poseStack, SubmitNodeCollector submits, Vec3 camera) {
			double bx = pos.getX(), by = pos.getY(), bz = pos.getZ();
			poseStack.pushPose();
			poseStack.translate(bx - camera.x, by - camera.y, bz - camera.z);
			submits.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, fill) -> {
				for (int i = 0; i < faceBoxes.size(); i++)
					face(fill, pose.pose(), faceBoxes.get(i).move(-bx, -by, -bz), faceSides.get(i), FILL);
			});
			float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
			for (AABB box : grid)
				edges(poseStack, submits, box.move(-bx, -by, -bz), GRID, width);
			if (frame != null)
				edges(poseStack, submits, frame.move(-bx, -by, -bz), FRAME, width * 1.4F);
			edges(poseStack, submits, origin.move(-bx, -by, -bz), ORIGIN, width * 1.2F);
			poseStack.popPose();
		}
	}

	public static void init() {
		LevelRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((context, hit) -> current = extract(context.level(), hit));
		LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
			Blueprint blueprint = current;
			if (blueprint == null || !blueprint.pos().equals(outline.pos()))
				return true;
			blueprint.draw(context.poseStack(), context.submitNodeCollector(), context.levelState().cameraRenderState.pos);
			return false;
		});
		UseItemCallback.EVENT.register(AreaPreview::onUseItem);
		ClientTickEvents.START_CLIENT_TICK.register(minecraft -> {
			if (minecraft.player != null)
				SpaxerBalance.update(minecraft.player);
		});
		ClientTickEvents.END_CLIENT_TICK.register(AreaPreview::radianceGlow);
	}

	@Nullable
	private static Blueprint extract(ClientLevel level, @Nullable HitResult result) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || level == null || !isEnabled() || player.isShiftKeyDown() || player.isCreative() || player.isSpectator())
			return null;
		ItemStack tool = player.getMainHandItem();
		if (!SpaxerArea.isSpaxer(tool) || !(result instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
			return null;
		BlockPos origin = hit.getBlockPos();
		BlockState originState = level.getBlockState(origin);
		if (!SpaxerArea.canStartArea(level, origin, originState))
			return null;
		Direction face = hit.getDirection();
		Set<BlockPos> area = SpaxerArea.area(level, player, origin, originState, face, tool);
		if (area.isEmpty() && !SpaxerConfig.AREA.get())
			return null;
		return blueprint(level, player, origin, face, tool, area);
	}

	private static Blueprint blueprint(ClientLevel level, Player player, BlockPos origin, Direction face, ItemStack tool, Set<BlockPos> area) {
		Set<BlockPos> all = new HashSet<>(area);
		all.add(origin);
		List<AABB> faceBoxes = new ArrayList<>();
		List<Direction> faceSides = new ArrayList<>();
		for (BlockPos pos : all) {
			AABB box = bounds(level, player, pos).inflate(0.003D);
			for (Direction side : Direction.values()) {
				if (!all.contains(pos.relative(side))) {
					faceBoxes.add(box);
					faceSides.add(side);
				}
			}
		}
		List<AABB> grid = new ArrayList<>();
		for (BlockPos pos : area)
			grid.add(bounds(level, player, pos).inflate(0.005D));
		AABB frame = null;
		if (SpaxerConfig.AREA.get()) {
			frame = new AABB(origin);
			for (BlockPos pos : SpaxerArea.box(origin, face, tool))
				frame = frame.minmax(new AABB(pos));
			frame = frame.inflate(0.012D);
		}
		return new Blueprint(origin.immutable(), faceBoxes, faceSides, grid, frame, bounds(level, player, origin).inflate(0.008D));
	}

	private static AABB bounds(ClientLevel level, Player player, BlockPos pos) {
		VoxelShape shape = level.getBlockState(pos).getShape(level, pos, CollisionContext.of(player));
		return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
	}

	private static void edges(PoseStack poseStack, SubmitNodeCollector submits, AABB box, float[] c, float width) {
		int color = ((int) (c[3] * 255.0F) << 24) | ((int) (c[0] * 255.0F) << 16) | ((int) (c[1] * 255.0F) << 8) | (int) (c[2] * 255.0F);
		submits.submitShapeOutline(poseStack, Shapes.create(box), RenderTypes.lines(), color, width, false);
	}

	private static void face(VertexConsumer c, Matrix4fc m, AABB b, Direction side, float[] k) {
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

	private static void quad(VertexConsumer c, Matrix4fc m, float[] k, float... p) {
		for (int i = 0; i < 12; i += 3)
			c.addVertex(m, p[i], p[i + 1], p[i + 2]).setColor(k[0], k[1], k[2], k[3]);
	}

	private static InteractionResult onUseItem(Player player, Level level, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND || !SpaxerArea.isSpaxer(stack))
			return InteractionResult.PASS;
		if (player.getCooldowns().isOnCooldown(stack))
			return InteractionResult.PASS;
		String power = Powers.aimed(player, stack);
		if (power != null)
			return Powers.ready(player, stack, power) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
		if (Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && SpaxerItem.worksOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)))
			return InteractionResult.PASS;
		if (!player.getOffhandItem().isEmpty() && !player.isShiftKeyDown())
			return InteractionResult.PASS;
		if (useHeld)
			return InteractionResult.CONSUME;
		boolean on = PreviewSettings.toggle();
		playChime(on);
		player.sendOverlayMessage(Component.translatable(on ? "spaxers.area_preview.on" : "spaxers.area_preview.off"));
		return InteractionResult.SUCCESS;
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
			level.addParticle(ParticleTypes.SMALL_FLAME, x + (level.getRandom().nextDouble() - 0.5D) * 0.12D, player.getY() + 1.15D, z + (level.getRandom().nextDouble() - 0.5D) * 0.12D, 0.0D, 0.012D, 0.0D);
		}
	}

	private static void playChime(boolean on) {
		Holder<SoundEvent> chime = SoundEvents.NOTE_BLOCK_CHIME;
		SoundManager sounds = Minecraft.getInstance().getSoundManager();
		sounds.play(SimpleSoundInstance.forUI(chime, on ? 1.26F : 1.0F, 0.5F));
		sounds.play(SimpleSoundInstance.forUI(chime, on ? 1.5F : 0.84F, 0.4F));
	}

	public static boolean isEnabled() {
		return PreviewSettings.enabled();
	}
}
