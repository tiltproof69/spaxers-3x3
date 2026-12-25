package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class SpaxerEvents {
	private SpaxerEvents() {
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		DigSide.clicked(event.getPlayer(), event.getPos(), event.getFace());
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		if (event.getPos() != null)
			event.setNewSpeed(SpaxerArea.balancedSpeed(event.getPlayer(), event.getPlayer().level, event.getPos(), event.getState(), event.getNewSpeed()));
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getPlayer() instanceof ServerPlayer player))
			return;
		ItemStack stack = event.getItemStack();
		if (Thunderstrike.tryStrike(player, stack) || Whirlwind.tryThrow(player, stack) || Quake.tryQuake(player, stack)) {
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player)
			Radiance.tick(player);
	}
}
