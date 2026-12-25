package com.marvvinekk.spaxers.area;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;

public final class SpaxerBalance {
	private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("spaxers", "area_balance");

	private SpaxerBalance() {
	}

	public static void update(Player player) {
		BlockPos pos = null;
		if (SpaxerArea.isSpaxer(player.getMainHandItem()) && player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
			pos = hit.getBlockPos();
		update(player, pos);
	}

	public static void update(Player player, BlockPos pos) {
		AttributeInstance speed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
		if (speed == null)
			return;
		double factor = 1.0D;
		if (pos != null && SpaxerArea.isSpaxer(player.getMainHandItem()))
			factor = SpaxerArea.balanceFactor(player, player.level(), pos, player.level().getBlockState(pos));
		AttributeModifier current = speed.getModifier(ID);
		if (factor >= 0.9999D) {
			if (current != null)
				speed.removeModifier(ID);
		} else if (current == null || Math.abs(current.amount() - (factor - 1.0D)) > 1.0E-6D) {
			speed.addOrUpdateTransientModifier(new AttributeModifier(ID, factor - 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}
}
