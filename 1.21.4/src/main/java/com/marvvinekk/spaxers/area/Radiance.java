package com.marvvinekk.spaxers.area;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import com.marvvinekk.spaxers.init.SpaxersBlocks;

public final class Radiance {
	public static final int LIGHT = 14;
	static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private Radiance() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerArea.isSpaxer(stack) && SpaxerArea.level(stack, "radiance") > 0;
	}

	public static boolean isHolding(Player player) {
		return !player.isSpectator() && (hasIt(player.getMainHandItem()) || hasIt(player.getOffhandItem()));
	}

	private static boolean needsLight(Player player) {
		return !player.isSpectator() && (familyHasIt(player.getMainHandItem()) || familyHasIt(player.getOffhandItem()));
	}

	private static boolean familyHasIt(ItemStack stack) {
		return !stack.isEmpty() && Family.isFamily(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()) && SpaxerArea.level(stack, "radiance") > 0;
	}

	public static void makeRoom(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (Family.isLight(state) && state.getFluidState().isEmpty())
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET);
	}

	public static void tick(ServerPlayer player) {
		if (player.tickCount % 2 != 0 || !isHolding(player))
			return;
		ServerLevel level = player.serverLevel();
		BlockPos head = BlockPos.containing(player.getEyePosition());
		if (!place(level, head))
			place(level, head.below());
	}

	private static boolean place(ServerLevel level, BlockPos pos) {
		if (!level.isLoaded(pos))
			return false;
		BlockState state = level.getBlockState(pos);
		if (Family.isLight(state))
			return true;
		if (state.isAir()) {
			level.setBlock(pos, SpaxersBlocks.SPAXER_LIGHT.get().defaultBlockState(), QUIET);
			return true;
		}
		if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
			level.setBlock(pos, SpaxersBlocks.SPAXER_LIGHT.get().defaultBlockState().setValue(SpaxerLightBlock.WATERLOGGED, true), QUIET);
			return true;
		}
		return false;
	}

	public static boolean wanted(Level level, BlockPos pos) {
		for (Player player : level.players()) {
			if (!needsLight(player) || player.blockPosition().distSqr(pos) > 9.0D)
				continue;
			BlockPos head = BlockPos.containing(player.getEyePosition());
			if (head.equals(pos) || head.below().equals(pos))
				return true;
		}
		return false;
	}

	static BlockState emptied(BlockState light) {
		return light.getValue(SpaxerLightBlock.WATERLOGGED) ? Fluids.WATER.getSource(false).createLegacyBlock() : Blocks.AIR.defaultBlockState();
	}
}
