package com.marvvinekk.spaxers.area;

import net.minecraft.core.Direction;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.core.BlockPos;

import java.util.Set;

public final class SpaxerBreaking {
	private record Breaker(BlockPos pos, ServerPlayer player, BlockState state, Direction face, boolean container) {
	}

	private static final ThreadLocal<Breaker> CURRENT = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> INSIDE = ThreadLocal.withInitial(() -> Boolean.FALSE);

	private SpaxerBreaking() {
	}

	static void init() {
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
			if (!world.isClientSide() && !INSIDE.get() && player instanceof ServerPlayer serverPlayer) {
				if (SpaxerArea.isSpaxer(serverPlayer.getMainHandItem()))
					CURRENT.set(new Breaker(pos.immutable(), serverPlayer, state, SpaxerArea.targetedFace(serverPlayer, world, pos, state), blockEntity != null));
				else
					CURRENT.remove();
			}
			return true;
		});
	}

	public static void afterMine(Level world, BlockPos origin, LivingEntity entity, ItemStack tool) {
		Breaker breaker = CURRENT.get();
		CURRENT.remove();
		if (!(world instanceof ServerLevel level) || breaker == null || !breaker.pos().equals(origin) || breaker.player() != entity || tool.isEmpty())
			return;
		ServerPlayer player = breaker.player();
		Set<BlockPos> area = Set.of();
		if (!player.isShiftKeyDown() && SpaxerArea.canStartArea(level, origin, breaker.state())) {
			area = SpaxerArea.area(level, player, origin, breaker.state(), breaker.face(), tool);
			if (SpaxerConfig.TRICKS.get() && SpaxerArea.level(tool, "timber") > 0 && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "TIMBER")) {
				Set<BlockPos> logs = SpaxerArea.timberLogs(level, player, origin, breaker.state());
				TimberCare.felled(level, player, origin, logs, breaker.state());
				TimberCare.keepSoil(level, area, origin, logs);
			}
		}
		SpaxerDrops.afterBreak(level, player, tool, origin, area, breaker.container());
		GameType gameType = player.gameMode.getGameModeForPlayer();
		for (BlockPos pos : area) {
			BlockState state = level.getBlockState(pos);
			if (SpaxerArea.canSweep(level, player, pos, state) && level.mayInteract(player, pos))
				breakAsPlayer(level, player, gameType, pos, state, tool);
		}
	}

	private static void breakAsPlayer(ServerLevel level, ServerPlayer player, GameType gameType, BlockPos pos, BlockState state, ItemStack tool) {
		if (!tool.canDestroyBlock(state, level, pos, player))
			return;
		Block block = state.getBlock();
		if ((block instanceof GameMasterBlock && !player.canUseGameMasterBlocks()) || player.blockActionRestricted(level, pos, gameType))
			return;
		BlockEntity blockEntity = level.getBlockEntity(pos);
		INSIDE.set(Boolean.TRUE);
		try {
			if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, blockEntity)) {
				PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(level, player, pos, state, blockEntity);
				return;
			}
		} finally {
			INSIDE.set(Boolean.FALSE);
		}
		if (player.connection != null)
			player.connection.send(new ClientboundLevelEventPacket(2001, pos, Block.getId(state), false));
		BlockState broken = block.playerWillDestroy(level, pos, state, player);
		boolean removed = level.removeBlock(pos, false);
		if (removed) {
			PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, player, pos, broken, blockEntity);
			block.destroy(level, pos, broken);
		}
		if (removed && player.hasCorrectToolForDrops(broken))
			block.playerDestroy(level, player, pos, broken, blockEntity, tool.copy());
	}
}
