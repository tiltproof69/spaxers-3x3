package com.marvvinekk.spaxers.area;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.state.IBlockState;

public final class Radiance {
	public static final int LIGHT = 14;
	static final int QUIET = 2;

	private Radiance() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerArea.isSpaxer(stack) && SpaxerArea.level(stack, "radiance") > 0;
	}

	public static boolean isHolding(EntityPlayer player) {
		return !player.isSpectator() && (hasIt(player.getHeldItemMainhand()) || hasIt(player.getHeldItemOffhand()));
	}

	private static boolean needsLight(EntityPlayer player) {
		return !player.isSpectator() && (familyHasIt(player.getHeldItemMainhand()) || familyHasIt(player.getHeldItemOffhand()));
	}

	private static boolean familyHasIt(ItemStack stack) {
		return !stack.isEmpty() && Family.isFamily(stack.getItem().getRegistryName().getResourceDomain()) && SpaxerArea.level(stack, "radiance") > 0;
	}

	public static void tick(EntityPlayerMP player) {
		if (player.ticksExisted % 2 != 0 || !isHolding(player))
			return;
		BlockPos head = new BlockPos(player.getPositionEyes(1.0F));
		if (!place(player.world, head))
			place(player.world, head.down());
	}

	private static boolean place(World world, BlockPos pos) {
		if (!world.isBlockLoaded(pos))
			return false;
		IBlockState state = world.getBlockState(pos);
		if (Family.isLight(state))
			return true;
		if (world.isAirBlock(pos)) {
			world.setBlockState(pos, SpaxerEvents.SPAXER_LIGHT.getDefaultState(), QUIET);
			return true;
		}
		return false;
	}

	public static boolean wanted(World world, BlockPos pos) {
		for (EntityPlayer player : world.playerEntities) {
			if (!needsLight(player) || player.getPosition().distanceSq(pos) > 9.0D)
				continue;
			BlockPos head = new BlockPos(player.getPositionEyes(1.0F));
			if (head.equals(pos) || head.down().equals(pos))
				return true;
		}
		return false;
	}
}
