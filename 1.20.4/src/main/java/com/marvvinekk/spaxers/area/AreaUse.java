package com.marvvinekk.spaxers.area;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.bus.api.Event;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public final class AreaUse {
	private AreaUse() {
	}

	public static boolean allowed(ServerPlayer player, Level level, InteractionHand hand, BlockPos pos, Direction face, ItemStack tool) {
		if (SpaxerArea.isProtected(level.getBlockState(pos)) || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(face), face, tool))
			return false;
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5D), face, pos, false);
		PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, pos, hit);
		return !event.isCanceled() && event.getUseItem() != Event.Result.DENY;
	}
}
