package com.marvvinekk.spaxers.area;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.eventbus.api.Event;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;

public final class AreaUse {
	private AreaUse() {
	}

	public static boolean allowed(ServerPlayerEntity player, World level, Hand hand, BlockPos pos, Direction face, ItemStack tool) {
		if (SpaxerArea.isProtected(level.getBlockState(pos)) || !level.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos.offset(face), face, tool))
			return false;
		BlockRayTraceResult hit = new BlockRayTraceResult(Vector3d.copyCentered(pos).add(0.5D * face.getXOffset(), 0.5D * face.getYOffset(), 0.5D * face.getZOffset()), face, pos, false);
		PlayerInteractEvent.RightClickBlock event = ForgeHooks.onRightClickBlock(player, hand, pos, hit);
		return !event.isCanceled() && event.getUseItem() != Event.Result.DENY;
	}
}
