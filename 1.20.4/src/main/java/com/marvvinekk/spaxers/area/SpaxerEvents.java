package com.marvvinekk.spaxers.area;

import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.TickEvent;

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
		if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.ABORT)
			DigSide.clicked(event.getEntity(), event.getPos(), event.getFace());
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		event.getPosition().ifPresent(pos -> event.setNewSpeed(SpaxerArea.balancedSpeed(event.getEntity(), event.getEntity().level(), pos, event.getState(), event.getNewSpeed())));
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player))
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
