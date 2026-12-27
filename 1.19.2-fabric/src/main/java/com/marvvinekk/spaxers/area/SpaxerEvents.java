package com.marvvinekk.spaxers.area;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;

public final class SpaxerEvents {
	private static boolean initialised;

	private SpaxerEvents() {
	}

	public static synchronized void init() {
		if (initialised)
			return;
		initialised = true;
		SpaxerBreaking.init();
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer && (Thunderstrike.tryStrike(serverPlayer, stack) || Whirlwind.tryThrow(serverPlayer, stack) || Quake.tryQuake(serverPlayer, stack)))
				return InteractionResultHolder.success(stack);
			return InteractionResultHolder.pass(stack);
		});
		ServerTickEvents.START_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers())
				SpaxerBalance.update(player);
		});
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			DigSide.clicked(player, pos, direction);
			SpaxerBalance.update(player, pos);
			return InteractionResult.PASS;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers())
				Radiance.tick(player);
		});
		TimberCare.init();
	}
}
