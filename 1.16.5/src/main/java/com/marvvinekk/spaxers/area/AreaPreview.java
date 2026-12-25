package com.marvvinekk.spaxers.area;


import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.DrawHighlightEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.HandSide;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import java.util.Set;
import java.util.HashSet;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Dist.CLIENT)
public final class AreaPreview {
	private static final float[] FILL = { 0.16F, 0.47F, 0.96F, 0.14F };
	private static final float[] GRID = { 0.47F, 0.78F, 1.0F, 0.6F };
	private static final float[] FRAME = { 0.82F, 0.93F, 1.0F, 0.95F };
	private static final float[] ORIGIN = { 1.0F, 1.0F, 1.0F, 1.0F };
	private static boolean useHeld;

	private AreaPreview() {
	}

	@SubscribeEvent
	public static void onHighlightBlock(DrawHighlightEvent.HighlightBlock event) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientPlayerEntity player = minecraft.player;
		ClientWorld world = minecraft.world;
		if (player == null || world == null || !isEnabled() || player.isSneaking() || player.isCreative() || player.isSpectator())
			return;
		ItemStack tool = player.getHeldItemMainhand();
		if (!SpaxerArea.isSpaxer(tool))
			return;
		BlockRayTraceResult hit = event.getTarget();
		BlockPos origin = hit.getPos();
		BlockState originState = world.getBlockState(origin);
		if (!SpaxerArea.canStartArea(world, origin, originState))
			return;
		Set<BlockPos> area = SpaxerArea.area(world, player, origin, originState, hit.getFace(), tool);
		if (area.isEmpty() && !SpaxerConfig.AREA.get())
			return;
		drawBlueprint(event.getMatrix(), event.getBuffers(), event.getInfo().getProjectedView(), world, player, origin, hit.getFace(), tool, area);
		event.setCanceled(true);
	}

	private static void drawBlueprint(MatrixStack matrixStack, IRenderTypeBuffer buffers, Vector3d camera, ClientWorld world, PlayerEntity player, BlockPos origin, Direction face, ItemStack tool, Set<BlockPos> area) {
		Set<BlockPos> all = new HashSet<>(area);
		all.add(origin);
		Matrix4f matrix = matrixStack.getLast().getMatrix();
		IVertexBuilder fill = buffers.getBuffer(SpaxerRenderTypes.FILL);
		for (BlockPos pos : all) {
			AxisAlignedBB box = bounds(world, player, pos).grow(0.003D).offset(-camera.x, -camera.y, -camera.z);
			for (Direction side : Direction.values())
				if (!all.contains(pos.offset(side)))
					face(fill, matrix, box, side, FILL);
		}
		IVertexBuilder lines = buffers.getBuffer(RenderType.getLines());
		for (BlockPos pos : area)
			edges(matrixStack, lines, bounds(world, player, pos).grow(0.005D), camera, GRID);
		if (SpaxerConfig.AREA.get()) {
			AxisAlignedBB frame = new AxisAlignedBB(origin);
			for (BlockPos pos : SpaxerArea.box(origin, face, tool))
				frame = frame.union(new AxisAlignedBB(pos));
			edges(matrixStack, lines, frame.grow(0.012D), camera, FRAME);
		}
		edges(matrixStack, lines, bounds(world, player, origin).grow(0.008D), camera, ORIGIN);
	}

	private static AxisAlignedBB bounds(ClientWorld world, PlayerEntity player, BlockPos pos) {
		VoxelShape shape = world.getBlockState(pos).getShape(world, pos, ISelectionContext.forEntity(player));
		return shape.isEmpty() ? new AxisAlignedBB(pos) : shape.getBoundingBox().offset(pos);
	}

	private static void edges(MatrixStack matrixStack, IVertexBuilder lines, AxisAlignedBB box, Vector3d camera, float[] c) {
		WorldRenderer.drawBoundingBox(matrixStack, lines, box.offset(-camera.x, -camera.y, -camera.z), c[0], c[1], c[2], c[3]);
	}

	private static void face(IVertexBuilder c, Matrix4f m, AxisAlignedBB b, Direction side, float[] k) {
		float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
		switch (side) {
			case DOWN :
				quad(c, m, k, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
				break;
			case UP :
				quad(c, m, k, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
				break;
			case NORTH :
				quad(c, m, k, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
				break;
			case SOUTH :
				quad(c, m, k, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
				break;
			case WEST :
				quad(c, m, k, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
				break;
			default :
				quad(c, m, k, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
				break;
		}
	}

	private static void quad(IVertexBuilder c, Matrix4f m, float[] k, float... p) {
		for (int i = 0; i < 12; i += 3)
			c.pos(m, p[i], p[i + 1], p[i + 2]).color(k[0], k[1], k[2], k[3]).endVertex();
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (!event.getWorld().isRemote || event.getHand() != Hand.MAIN_HAND || !SpaxerArea.isSpaxer(event.getItemStack()))
			return;
		PlayerEntity player = event.getPlayer();
		String power = Powers.aimed(player, event.getItemStack());
		if (power != null) {
			event.setCancellationResult(Powers.ready(player, event.getItemStack(), power) ? ActionResultType.SUCCESS : ActionResultType.FAIL);
			event.setCanceled(true);
			return;
		}
		RayTraceResult aim = Minecraft.getInstance().objectMouseOver;
		if (aim instanceof BlockRayTraceResult && aim.getType() == RayTraceResult.Type.BLOCK && SpaxerItem.worksOn(new ItemUseContext(player, Hand.MAIN_HAND, (BlockRayTraceResult) aim)))
			return;
		if (!player.getHeldItemOffhand().isEmpty() && !player.isSneaking())
			return;
		if (useHeld) {
			event.setCancellationResult(ActionResultType.CONSUME);
			event.setCanceled(true);
			return;
		}
		boolean on = PreviewSettings.toggle();
		playChime(on);
		player.sendStatusMessage(new TranslationTextComponent(on ? "spaxers.area_preview.on" : "spaxers.area_preview.off"), true);
		event.setCancellationResult(ActionResultType.SUCCESS);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (event.phase == TickEvent.Phase.END)
			useHeld = minecraft.gameSettings.keyBindUseItem.isKeyDown();
		ClientWorld world = minecraft.world;
		if (event.phase != TickEvent.Phase.END || world == null || minecraft.isGamePaused() || world.getGameTime() % 3 != 0)
			return;
		for (AbstractClientPlayerEntity player : world.getPlayers()) {
			boolean main = Radiance.hasIt(player.getHeldItemMainhand());
			if (!main && !Radiance.hasIt(player.getHeldItemOffhand()))
				continue;
			if (player == minecraft.player && minecraft.gameSettings.getPointOfView().func_243192_a())
				continue;
			HandSide arm = main ? player.getPrimaryHand() : player.getPrimaryHand().opposite();
			float yaw = player.renderYawOffset * ((float) Math.PI / 180F);
			double side = arm == HandSide.RIGHT ? 1.0D : -1.0D;
			double x = player.getPosX() - MathHelper.sin(yaw) * 0.3D - MathHelper.cos(yaw) * 0.38D * side;
			double z = player.getPosZ() + MathHelper.cos(yaw) * 0.3D - MathHelper.sin(yaw) * 0.38D * side;
			world.addParticle(ParticleTypes.FLAME, x + (world.rand.nextDouble() - 0.5D) * 0.12D, player.getPosY() + 1.15D, z + (world.rand.nextDouble() - 0.5D) * 0.12D, 0.0D, 0.006D, 0.0D);
		}
	}

	private static void playChime(boolean on) {
		SoundHandler sounds = Minecraft.getInstance().getSoundHandler();
		sounds.play(SimpleSound.master(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, on ? 1.26F : 1.0F, 0.5F));
		sounds.play(SimpleSound.master(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, on ? 1.5F : 0.84F, 0.4F));
	}

	public static boolean isEnabled() {
		return PreviewSettings.enabled();
	}
}
