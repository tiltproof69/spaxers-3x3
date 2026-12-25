package com.marvvinekk.spaxers.area;

import net.minecraftforge.common.ForgeHooks;

import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import net.minecraft.world.GameType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.BlockStructure;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.Block;

import java.util.Set;
import java.util.Collections;

public final class SpaxerBreaking {
	private SpaxerBreaking() {
	}

	public static void afterMine(World world, BlockPos origin, EntityLivingBase entity, ItemStack tool) {
		if (!(world instanceof WorldServer) || !(entity instanceof EntityPlayerMP) || tool.isEmpty())
			return;
		WorldServer level = (WorldServer) world;
		EntityPlayerMP player = (EntityPlayerMP) entity;
		IBlockState originState = level.getBlockState(origin);
		boolean container = level.getTileEntity(origin) != null;
		Set<BlockPos> area = Collections.emptySet();
		if (!player.isSneaking() && SpaxerArea.canStartArea(level, origin, originState)) {
			area = SpaxerArea.area(level, player, origin, originState, SpaxerArea.targetedFace(player, level, origin, originState), tool);
			if (SpaxerConfig.tricks.enabled && SpaxerArea.level(tool, "timber") > 0 && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "timber.enabled")) {
				Set<BlockPos> logs = SpaxerArea.timberLogs(level, player, origin, originState);
				TimberCare.felled(level, player, origin, logs, originState);
				TimberCare.keepSoil(level, area, origin, logs);
			}
		}
		SpaxerDrops.afterBreak(level, player, tool, origin, area, container);
		GameType gameType = player.interactionManager.getGameType();
		for (BlockPos pos : area) {
			IBlockState state = level.getBlockState(pos);
			if (SpaxerArea.canSweep(level, player, pos, state) && level.isBlockModifiable(player, pos) && level.getWorldBorder().contains(pos))
				breakAsPlayer(level, player, gameType, pos, state, tool);
		}
	}

	private static void breakAsPlayer(World world, EntityPlayerMP player, GameType gameType, BlockPos pos, IBlockState state, ItemStack tool) {
		int exp = ForgeHooks.onBlockBreakEvent(world, gameType, player, pos);
		if (exp == -1)
			return;
		Block block = state.getBlock();
		if ((block instanceof BlockCommandBlock || block instanceof BlockStructure) && !player.canUseCommandBlock())
			return;
		TileEntity tileEntity = world.getTileEntity(pos);
		world.playEvent(2001, pos, Block.getStateId(state));
		boolean canHarvest = block.canHarvestBlock(world, pos, player);
		boolean removed = block.removedByPlayer(state, world, pos, player, canHarvest);
		if (removed)
			block.onBlockDestroyedByPlayer(world, pos, state);
		if (removed && canHarvest)
			block.harvestBlock(world, player, pos, state, tileEntity, tool.copy());
		if (removed && exp > 0)
			block.dropXpOnBlockBreak(world, pos, exp);
	}
}
