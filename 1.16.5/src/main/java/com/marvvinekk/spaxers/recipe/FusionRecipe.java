package com.marvvinekk.spaxers.recipe;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.registries.ForgeRegistries;

import com.google.gson.JsonObject;

import net.minecraftforge.registries.ForgeRegistryEntry;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;

import com.marvvinekk.spaxers.init.SpaxersRecipes;
import com.marvvinekk.spaxers.area.SpaxerConfig;

public class FusionRecipe extends ShapedRecipe {
	private static final List<String> PRIORITY = ImmutableList.of("hammers", "double_axes", "spades");
	private static final List<String> TOOLS = ImmutableList.of("_hammer", "_double_axe", "_spade");
	private static final Set<String> POWERS = ImmutableSet.of("thunderstrike", "whirlwind", "quake");

	public FusionRecipe(ShapedRecipe shaped) {
		super(shaped.getId(), shaped.getGroup(), shaped.getWidth(), shaped.getHeight(), shaped.getIngredients(), shaped.getRecipeOutput());
	}

	@Override
	public boolean matches(CraftingInventory input, World level) {
		return SpaxerConfig.FUSION.get() && super.matches(input, level);
	}

	@Override
	public ItemStack getCraftingResult(CraftingInventory input) {
		ItemStack spaxer = super.getCraftingResult(input);
		List<ItemStack> tools = new ArrayList<>();
		for (int slot = 0; slot < input.getSizeInventory(); slot++) {
			ItemStack stack = input.getStackInSlot(slot);
			if (role(stack) >= 0)
				tools.add(stack);
		}
		tools.sort(Comparator.comparingInt(FusionRecipe::role));
		merge(spaxer, tools);
		return spaxer;
	}

	private static int role(ItemStack stack) {
		if (stack.isEmpty() || !stack.isDamageable())
			return -1;
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
		int role = PRIORITY.indexOf(id.getNamespace());
		return role >= 0 && id.getPath().endsWith(TOOLS.get(role)) ? role : -1;
	}

	static void merge(ItemStack spaxer, List<ItemStack> tools) {
		Map<Enchantment, Integer> out = new LinkedHashMap<>();
		Map<String, Enchantment> byName = new HashMap<>();
		boolean power = false;
		double wear = 0.0D;
		int cost = 0;
		for (ItemStack tool : tools) {
			wear += tool.getMaxDamage() > 0 ? (double) tool.getDamage() / tool.getMaxDamage() : 0.0D;
			cost = Math.max(cost, tool.getRepairCost());
			for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(tool).entrySet()) {
				Enchantment enchantment = entry.getKey();
				String name = name(enchantment);
				Enchantment same = byName.get(name);
				if (same != null) {
					out.merge(same, entry.getValue(), Math::max);
					continue;
				}
				if (!enchantment.isCurse()) {
					if (POWERS.contains(name) && power)
						continue;
					boolean compatible = true;
					for (Enchantment existing : out.keySet())
						compatible &= existing.isCurse() || existing.isCompatibleWith(enchantment);
					if (!compatible)
						continue;
				}
				out.put(enchantment, entry.getValue());
				byName.put(name, enchantment);
				power |= POWERS.contains(name);
			}
		}
		EnchantmentHelper.setEnchantments(out, spaxer);
		if (cost > 0)
			spaxer.setRepairCost(cost);
		if (!tools.isEmpty())
			spaxer.setDamage((int) Math.round(wear / tools.size() * spaxer.getMaxDamage()));
	}

	private static String name(Enchantment enchantment) {
		ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
		if (id == null)
			return enchantment.getName();
		return PRIORITY.contains(id.getNamespace()) || "spaxers".equals(id.getNamespace()) ? id.getPath() : id.toString();
	}

	@Override
	public IRecipeSerializer<?> getSerializer() {
		return SpaxersRecipes.FUSION.get();
	}

	public static class Serializer extends ForgeRegistryEntry<IRecipeSerializer<?>> implements IRecipeSerializer<FusionRecipe> {
		@Override
		public FusionRecipe read(ResourceLocation id, JsonObject json) {
			return new FusionRecipe(IRecipeSerializer.CRAFTING_SHAPED.read(id, json));
		}

		@Override
		public FusionRecipe read(ResourceLocation id, PacketBuffer buffer) {
			ShapedRecipe shaped = IRecipeSerializer.CRAFTING_SHAPED.read(id, buffer);
			return shaped == null ? null : new FusionRecipe(shaped);
		}

		@Override
		public void write(PacketBuffer buffer, FusionRecipe recipe) {
			IRecipeSerializer.CRAFTING_SHAPED.write(buffer, recipe);
		}
	}
}
