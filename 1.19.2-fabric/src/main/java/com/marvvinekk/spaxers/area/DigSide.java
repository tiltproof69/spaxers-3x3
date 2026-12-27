package com.marvvinekk.spaxers.area;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

public final class DigSide {
	private static UUID digger;
	private static int tick;
	private static BlockPos block;
	private static Direction side;

	private DigSide() {
	}

	public static void clicked(Player player, BlockPos pos, @Nullable Direction face) {
		if (!(player instanceof ServerPlayer))
			return;
		digger = player.getUUID();
		tick = player.tickCount;
		block = pos.immutable();
		side = face;
	}

	@Nullable
	static Direction of(Entity entity, BlockPos pos) {
		return entity instanceof ServerPlayer && entity.tickCount == tick && pos.equals(block) && entity.getUUID().equals(digger) ? side : null;
	}
}
