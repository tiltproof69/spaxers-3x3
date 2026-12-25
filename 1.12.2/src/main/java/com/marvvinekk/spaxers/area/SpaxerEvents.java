package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumActionResult;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.block.Block;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class SpaxerEvents {
	public static Block SPAXER_LIGHT;
	private static final Queue<Runnable> LATER = new ConcurrentLinkedQueue<>();

	private SpaxerEvents() {
	}

	static void later(Runnable task) {
		LATER.add(task);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		DigSide.clicked(event.getEntityPlayer(), event.getPos(), event.getFace());
	}

	@SubscribeEvent
	public static void registerBlocks(RegistryEvent.Register<Block> event) {
		SPAXER_LIGHT = new SpaxerLightBlock();
		event.getRegistry().register(SPAXER_LIGHT);
	}

	@SubscribeEvent
	public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
		event.getRegistry().register(EntityEntryBuilder.create().entity(SpaxerBoltEntity.class).id(new ResourceLocation(SpaxersMod.MODID, "spaxer_bolt"), 1)
				.name(SpaxersMod.MODID + ".spaxer_bolt").tracker(64, 20, false).build());
		event.getRegistry().register(EntityEntryBuilder.create().entity(WhirlwindEntity.class).id(new ResourceLocation(SpaxersMod.MODID, "whirlwind"), 2)
				.name(SpaxersMod.MODID + ".whirlwind").tracker(64, 20, false).build());
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		if (event.getPos() != null)
			event.setNewSpeed(SpaxerArea.balancedSpeed(event.getEntityPlayer(), event.getEntityPlayer().world, event.getPos(), event.getState(), event.getNewSpeed()));
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if (event.getHand() != EnumHand.MAIN_HAND || !(event.getEntityPlayer() instanceof EntityPlayerMP))
			return;
		EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
		ItemStack stack = event.getItemStack();
		if (Thunderstrike.tryStrike(player, stack) || Whirlwind.tryThrow(player, stack) || Quake.tryQuake(player, stack)) {
			event.setCancellationResult(EnumActionResult.SUCCESS);
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.player instanceof EntityPlayerMP) {
			EnchantmentCleaner.tick((EntityPlayerMP) event.player);
			Radiance.tick((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		Runnable task;
		while ((task = LATER.poll()) != null)
			task.run();
	}
}
