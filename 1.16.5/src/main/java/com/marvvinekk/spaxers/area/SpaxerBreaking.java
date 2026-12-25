package com.marvvinekk.spaxers.area;

import net.minecraftforge.common.ForgeHooks;

import net.minecraft.block.StructureBlock;
import net.minecraft.block.JigsawBlock;
import net.minecraft.block.CommandBlockBlock;
import net.minecraft.block.BlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.GameType;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.network.play.server.SPlaySoundEventPacket;
import net.minecraft.util.math.BlockPos;

import java.util.Set;
import java.util.Collections;

public final class SpaxerBreaking {
	private SpaxerBreaking() {
	}

	public static void afterMine(World world, BlockPos origin, LivingEntity entity, ItemStack tool) {
		if (!(world instanceof ServerWorld) || !(entity instanceof ServerPlayerEntity) || tool.isEmpty())
			return;
		ServerWorld level = (ServerWorld) world;
		ServerPlayerEntity player = (ServerPlayerEntity) entity;
		BlockState originState = level.getBlockState(origin);
		boolean container = level.getTileEntity(origin) != null;
		Set<BlockPos> area = Collections.emptySet();
		if (!player.isSneaking() && SpaxerArea.canStartArea(level, origin, originState)) {
			area = SpaxerArea.area(level, player, origin, originState, SpaxerArea.targetedFace(player, level, origin, originState), tool);
			if (SpaxerConfig.TRICKS.get() && SpaxerArea.level(tool, "timber") > 0 && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "TIMBER")) {
				Set<BlockPos> logs = SpaxerArea.timberLogs(level, player, origin, originState);
				TimberCare.felled(level, player, origin, logs, originState);
				TimberCare.keepSoil(level, area, origin, logs);
			}
		}
		SpaxerDrops.afterBreak(level, player, tool, origin, area, container);
		GameType gameType = player.interactionManager.getGameType();
		for (BlockPos pos : area) {
			BlockState state = level.getBlockState(pos);
			if (SpaxerArea.canSweep(level, player, pos, state) && level.isBlockModifiable(player, pos))
				breakAsPlayer(level, player, gameType, pos, state, tool);
		}
	}

	private static void breakAsPlayer(ServerWorld level, ServerPlayerEntity player, GameType gameType, BlockPos pos, BlockState state, ItemStack tool) {
		int exp = ForgeHooks.onBlockBreakEvent(level, gameType, player, pos);
		if (exp == -1)
			return;
		Block block = state.getBlock();
		boolean gameMaster = block instanceof CommandBlockBlock || block instanceof StructureBlock || block instanceof JigsawBlock;
		if ((gameMaster && !player.canUseCommandBlock()) || player.blockActionRestricted(level, pos, gameType))
			return;
		TileEntity tileEntity = level.getTileEntity(pos);
		boolean canHarvest = state.canHarvestBlock(level, pos, player);
		if (player.connection != null)
			player.connection.sendPacket(new SPlaySoundEventPacket(2001, pos, Block.getStateId(state), false));
		boolean removed = state.removedByPlayer(level, pos, player, canHarvest, level.getFluidState(pos));
		if (removed)
			block.onPlayerDestroy(level, pos, state);
		if (removed && canHarvest)
			block.harvestBlock(level, player, pos, state, tileEntity, tool.copy());
		if (removed && exp > 0)
			block.dropXpOnBlockBreak(level, pos, exp);
	}
}
