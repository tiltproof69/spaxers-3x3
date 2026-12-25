package com.marvvinekk.spaxers.area;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public final class Powers {
	public static final String THUNDERSTRIKE = "thunderstrike";
	public static final String WHIRLWIND = "whirlwind";
	public static final String QUAKE = "quake";
	private static final Map<String, List<Item>> TOOLS = new ConcurrentHashMap<>();

	private Powers() {
	}

	private static List<Item> tools(String power) {
		return TOOLS.computeIfAbsent(power, p -> {
			String mod = p.equals(THUNDERSTRIKE) ? "hammers" : p.equals(WHIRLWIND) ? "double_axes" : "spades";
			String ending = p.equals(THUNDERSTRIKE) ? "_hammer" : p.equals(WHIRLWIND) ? "_double_axe" : "_spade";
			List<Item> tools = new ArrayList<>();
			for (Item item : BuiltInRegistries.ITEM) {
				ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
				if (id != null && mod.equals(id.getNamespace()) && id.getPath().endsWith(ending))
					tools.add(item);
			}
			return tools;
		});
	}

	@Nullable
	public static String aimed(Player player, ItemStack stack) {
		if (Thunderstrike.hasIt(stack) && Thunderstrike.target(player) != null)
			return THUNDERSTRIKE;
		if (Whirlwind.hasIt(stack) && !SpaxerArea.shieldFirst(player) && Whirlwind.target(player) != null)
			return WHIRLWIND;
		return Quake.hasIt(stack) && Quake.target(player) != null ? QUAKE : null;
	}

	public static boolean ready(Player player, ItemStack stack, String power) {
		if (player.getCooldowns().isOnCooldown(stack))
			return false;
		for (Item tool : tools(power))
			if (player.getCooldowns().isOnCooldown(new ItemStack(tool)))
				return false;
		return true;
	}

	public static void cooldown(Player player, String power, int ticks) {
		for (Item tool : tools(power))
			player.getCooldowns().addCooldown(new ItemStack(tool), ticks);
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (SpaxerArea.isSpaxer(stack) && SpaxerArea.level(stack, power) > 0)
				player.getCooldowns().addCooldown(stack, ticks);
		}
	}
}
