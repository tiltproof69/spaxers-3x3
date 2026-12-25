package com.marvvinekk.spaxers.area;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;

import net.minecraft.world.World;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumActionResult;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.Minecraft;
import net.minecraft.block.state.IBlockState;

import java.util.Set;
import java.util.HashSet;

import com.marvvinekk.spaxers.item.SpaxerItem;

@Mod.EventBusSubscriber(modid = "spaxers", value = Side.CLIENT)
public final class AreaPreview {
	private static final float[] FILL = { 0.16F, 0.47F, 0.96F, 0.14F };
	private static final float[] GRID = { 0.47F, 0.78F, 1.0F, 0.6F };
	private static final float[] FRAME = { 0.82F, 0.93F, 1.0F, 0.95F };
	private static final float[] ORIGIN = { 1.0F, 1.0F, 1.0F, 1.0F };
	private static boolean useHeld;

	private AreaPreview() {
	}

	@SubscribeEvent
	public static void onHighlightBlock(DrawBlockHighlightEvent event) {
		RayTraceResult target = event.getTarget();
		EntityPlayer player = event.getPlayer();
		if (event.getSubID() != 0 || target == null || target.typeOfHit != RayTraceResult.Type.BLOCK || player == null || !isEnabled())
			return;
		if (player.isSneaking() || player.isCreative() || player.isSpectator())
			return;
		ItemStack tool = player.getHeldItemMainhand();
		if (!SpaxerArea.isSpaxer(tool))
			return;
		World world = player.world;
		BlockPos origin = target.getBlockPos();
		IBlockState originState = world.getBlockState(origin);
		if (!SpaxerArea.canStartArea(world, origin, originState))
			return;
		Set<BlockPos> area = SpaxerArea.area(world, player, origin, originState, target.sideHit, tool);
		if (area.isEmpty() && !SpaxerConfig.area.enabled)
			return;
		float partialTicks = event.getPartialTicks();
		double dx = player.lastTickPosX + (player.posX - player.lastTickPosX) * (double) partialTicks;
		double dy = player.lastTickPosY + (player.posY - player.lastTickPosY) * (double) partialTicks;
		double dz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * (double) partialTicks;
		drawBlueprint(world, origin, target.sideHit, tool, area, dx, dy, dz);
		event.setCanceled(true);
	}

	private static void drawBlueprint(World world, BlockPos origin, EnumFacing face, ItemStack tool, Set<BlockPos> area, double dx, double dy, double dz) {
		Set<BlockPos> all = new HashSet<>(area);
		all.add(origin);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.disableTexture2D();
		GlStateManager.depthMask(false);
		GlStateManager.disableCull();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		for (BlockPos pos : all) {
			AxisAlignedBB box = bounds(world, pos).grow(0.003D).offset(-dx, -dy, -dz);
			for (EnumFacing side : EnumFacing.values())
				if (!all.contains(pos.offset(side)))
					face(buffer, box, side, FILL);
		}
		tessellator.draw();
		GlStateManager.enableCull();
		GlStateManager.glLineWidth(2.0F);
		for (BlockPos pos : area)
			edges(bounds(world, pos).grow(0.005D).offset(-dx, -dy, -dz), GRID);
		if (SpaxerConfig.area.enabled) {
			AxisAlignedBB frame = new AxisAlignedBB(origin);
			for (BlockPos pos : SpaxerArea.box(origin, face, tool))
				frame = frame.union(new AxisAlignedBB(pos));
			GlStateManager.glLineWidth(3.0F);
			edges(frame.grow(0.012D).offset(-dx, -dy, -dz), FRAME);
		}
		GlStateManager.glLineWidth(2.5F);
		edges(bounds(world, origin).grow(0.008D).offset(-dx, -dy, -dz), ORIGIN);
		GlStateManager.depthMask(true);
		GlStateManager.enableTexture2D();
		GlStateManager.disableBlend();
	}

	private static AxisAlignedBB bounds(World world, BlockPos pos) {
		return world.getBlockState(pos).getSelectedBoundingBox(world, pos);
	}

	private static void edges(AxisAlignedBB box, float[] c) {
		RenderGlobal.drawSelectionBoundingBox(box, c[0], c[1], c[2], c[3]);
	}

	private static void face(BufferBuilder c, AxisAlignedBB b, EnumFacing side, float[] k) {
		double x0 = b.minX, y0 = b.minY, z0 = b.minZ, x1 = b.maxX, y1 = b.maxY, z1 = b.maxZ;
		switch (side) {
			case DOWN :
				quad(c, k, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
				break;
			case UP :
				quad(c, k, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
				break;
			case NORTH :
				quad(c, k, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
				break;
			case SOUTH :
				quad(c, k, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
				break;
			case WEST :
				quad(c, k, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
				break;
			default :
				quad(c, k, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
				break;
		}
	}

	private static void quad(BufferBuilder c, float[] k, double... p) {
		for (int i = 0; i < 12; i += 3)
			c.pos(p[i], p[i + 1], p[i + 2]).color(k[0], k[1], k[2], k[3]).endVertex();
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (!event.getWorld().isRemote || event.getHand() != EnumHand.MAIN_HAND || !SpaxerArea.isSpaxer(event.getItemStack()))
			return;
		EntityPlayer player = event.getEntityPlayer();
		ItemStack held = event.getItemStack();
		String power = Powers.aimed(player, held);
		if (power != null) {
			event.setCancellationResult(Powers.ready(player, held, power) ? EnumActionResult.SUCCESS : EnumActionResult.FAIL);
			event.setCanceled(true);
			return;
		}
		RayTraceResult aim = Minecraft.getMinecraft().objectMouseOver;
		if (aim != null && aim.typeOfHit == RayTraceResult.Type.BLOCK && SpaxerItem.worksOn(event.getWorld().getBlockState(aim.getBlockPos())))
			return;
		if (!player.getHeldItemOffhand().isEmpty() && !player.isSneaking())
			return;
		if (useHeld) {
			event.setCancellationResult(EnumActionResult.SUCCESS);
			event.setCanceled(true);
			return;
		}
		boolean on = PreviewSettings.toggle();
		playChime(on);
		player.sendStatusMessage(new TextComponentTranslation(on ? "spaxers.area_preview.on" : "spaxers.area_preview.off"), true);
		event.setCancellationResult(EnumActionResult.SUCCESS);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		Minecraft minecraft = Minecraft.getMinecraft();
		if (event.phase == TickEvent.Phase.END)
			useHeld = minecraft.gameSettings.keyBindUseItem.isKeyDown();
		World world = minecraft.world;
		if (event.phase != TickEvent.Phase.END || world == null || minecraft.isGamePaused() || world.getTotalWorldTime() % 3 != 0)
			return;
		for (EntityPlayer player : world.playerEntities) {
			boolean main = Radiance.hasIt(player.getHeldItemMainhand());
			if (!main && !Radiance.hasIt(player.getHeldItemOffhand()))
				continue;
			if (player == minecraft.player && minecraft.gameSettings.thirdPersonView == 0)
				continue;
			EnumHandSide arm = main ? player.getPrimaryHand() : player.getPrimaryHand().opposite();
			float yaw = player.renderYawOffset * ((float) Math.PI / 180F);
			double side = arm == EnumHandSide.RIGHT ? 1.0D : -1.0D;
			double x = player.posX - MathHelper.sin(yaw) * 0.3D - MathHelper.cos(yaw) * 0.38D * side;
			double z = player.posZ + MathHelper.cos(yaw) * 0.3D - MathHelper.sin(yaw) * 0.38D * side;
			world.spawnParticle(EnumParticleTypes.FLAME, x + (world.rand.nextDouble() - 0.5D) * 0.12D, player.posY + 1.15D, z + (world.rand.nextDouble() - 0.5D) * 0.12D, 0.0D, 0.006D, 0.0D);
		}
	}

	private static void playChime(boolean on) {
		SoundHandler sounds = Minecraft.getMinecraft().getSoundHandler();
		sounds.playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.BLOCK_NOTE_CHIME, on ? 1.26F : 1.0F));
		sounds.playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.BLOCK_NOTE_CHIME, on ? 1.5F : 0.84F));
	}

	public static boolean isEnabled() {
		return PreviewSettings.enabled();
	}
}
