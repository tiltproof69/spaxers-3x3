package com.marvvinekk.spaxers.area;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.common.eventhandler.Event;

import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayerMP;

public final class AreaUse {
	private AreaUse() {
	}

	public static boolean allowed(EntityPlayerMP player, World level, EnumHand hand, BlockPos pos, EnumFacing face, ItemStack tool) {
		if (SpaxerArea.isProtected(level.getBlockState(pos)) || !level.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos.offset(face), face, tool))
			return false;
		PlayerInteractEvent.RightClickBlock event = ForgeHooks.onRightClickBlock(player, hand, pos, face, new Vec3d(pos).addVector(0.5D + 0.5D * face.getFrontOffsetX(), 0.5D + 0.5D * face.getFrontOffsetY(), 0.5D + 0.5D * face.getFrontOffsetZ()));
		return !event.isCanceled() && event.getUseItem() != Event.Result.DENY;
	}
}
