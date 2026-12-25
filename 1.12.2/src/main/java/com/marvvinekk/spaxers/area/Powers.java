package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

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
			for (Item item : ForgeRegistries.ITEMS) {
				ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
				if (id != null && mod.equals(id.getResourceDomain()) && id.getResourcePath().endsWith(ending))
					tools.add(item);
			}
			return tools;
		});
	}

	@Nullable
	public static String aimed(EntityPlayer player, ItemStack stack) {
		if (Thunderstrike.hasIt(stack) && Thunderstrike.target(player) != null)
			return THUNDERSTRIKE;
		if (Whirlwind.hasIt(stack) && !SpaxerArea.shieldFirst(player) && Whirlwind.target(player) != null)
			return WHIRLWIND;
		return Quake.hasIt(stack) && Quake.target(player) != null ? QUAKE : null;
	}

	public static boolean ready(EntityPlayer player, ItemStack stack, String power) {
		if (player.getCooldownTracker().hasCooldown(stack.getItem()))
			return false;
		for (Item tool : tools(power))
			if (player.getCooldownTracker().hasCooldown(tool))
				return false;
		return true;
	}

	public static void cooldown(EntityPlayer player, String power, int ticks) {
		for (Item tool : tools(power))
			player.getCooldownTracker().setCooldown(tool, ticks);
		for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
			ItemStack stack = player.inventory.getStackInSlot(i);
			if (SpaxerArea.isSpaxer(stack) && SpaxerArea.level(stack, power) > 0)
				player.getCooldownTracker().setCooldown(stack.getItem(), ticks);
		}
	}
}
