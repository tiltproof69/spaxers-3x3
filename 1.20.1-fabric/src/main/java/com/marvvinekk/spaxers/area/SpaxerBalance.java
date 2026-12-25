package com.marvvinekk.spaxers.area;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;

import java.util.WeakHashMap;
import java.util.Map;
import java.util.Collections;

public final class SpaxerBalance {
	private static final Map<Player, Factor> SERVER = Collections.synchronizedMap(new WeakHashMap<>());
	private static final Map<Player, Factor> CLIENT = Collections.synchronizedMap(new WeakHashMap<>());
	private static final ThreadLocal<Boolean> RAW = ThreadLocal.withInitial(() -> Boolean.FALSE);

	private SpaxerBalance() {
	}

	private record Factor(ItemStack tool, float value) {
	}

	private static Map<Player, Factor> factors(Player player) {
		return player.level().isClientSide ? CLIENT : SERVER;
	}

	public static void update(Player player) {
		BlockPos pos = null;
		if (SpaxerArea.isSpaxer(player.getMainHandItem()) && player.pick(player.isCreative() ? 5.0D : 4.5D, 1.0F, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
			pos = hit.getBlockPos();
		update(player, pos);
	}

	public static void update(Player player, BlockPos pos) {
		ItemStack tool = player.getMainHandItem();
		double factor = 1.0D;
		if (pos != null && SpaxerArea.isSpaxer(tool)) {
			RAW.set(Boolean.TRUE);
			try {
				factor = SpaxerArea.balanceFactor(player, player.level(), pos, player.level().getBlockState(pos));
			} finally {
				RAW.set(Boolean.FALSE);
			}
		}
		if (factor >= 0.9999D)
			factors(player).remove(player);
		else
			factors(player).put(player, new Factor(tool, (float) factor));
	}

	public static float apply(Player player, float speed) {
		if (RAW.get())
			return speed;
		Factor factor = factors(player).get(player);
		return factor != null && factor.tool == player.getMainHandItem() ? speed * factor.value : speed;
	}
}
