package com.marvvinekk.spaxers.area;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

import javax.annotation.Nullable;

public final class DigSide {
	private static UUID digger;
	private static int tick;
	private static BlockPos block;
	private static EnumFacing side;

	private DigSide() {
	}

	public static void clicked(EntityPlayer player, BlockPos pos, @Nullable EnumFacing face) {
		if (!(player instanceof EntityPlayerMP))
			return;
		digger = player.getUniqueID();
		tick = player.ticksExisted;
		block = pos.toImmutable();
		side = face;
	}

	@Nullable
	static EnumFacing of(Entity entity, BlockPos pos) {
		return entity instanceof EntityPlayerMP && entity.ticksExisted == tick && pos.equals(block) && entity.getUniqueID().equals(digger) ? side : null;
	}
}
