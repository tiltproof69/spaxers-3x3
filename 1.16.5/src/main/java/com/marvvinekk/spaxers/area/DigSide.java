package com.marvvinekk.spaxers.area;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

import javax.annotation.Nullable;

public final class DigSide {
	private static UUID digger;
	private static int tick;
	private static BlockPos block;
	private static Direction side;

	private DigSide() {
	}

	public static void clicked(PlayerEntity player, BlockPos pos, @Nullable Direction face) {
		if (!(player instanceof ServerPlayerEntity))
			return;
		digger = player.getUniqueID();
		tick = player.ticksExisted;
		block = pos.toImmutable();
		side = face;
	}

	@Nullable
	static Direction of(Entity entity, BlockPos pos) {
		return entity instanceof ServerPlayerEntity && entity.ticksExisted == tick && pos.equals(block) && entity.getUniqueID().equals(digger) ? side : null;
	}
}
