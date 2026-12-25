package com.marvvinekk.spaxers.recipe;

import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.common.crafting.IRecipeFactory;
import net.minecraftforge.common.crafting.CraftingHelper;

import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;

import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.Family;

import com.google.gson.JsonObject;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableList;

public class FusionRecipe extends ShapedOreRecipe {
	private static final List<String> PRIORITY = ImmutableList.of("hammers", "double_axes", "spades");
	private static final Set<String> POWERS = ImmutableSet.of("thunderstrike", "whirlwind", "quake");

	public FusionRecipe(ResourceLocation group, ItemStack result, CraftingHelper.ShapedPrimer primer) {
		super(group, result, primer);
	}

	@Override
	public boolean matches(InventoryCrafting input, World world) {
		return SpaxerConfig.fusion.enabled && super.matches(input, world);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting input) {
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
		if (stack.isEmpty() || !stack.isItemStackDamageable())
			return -1;
		for (int role = 0; role < PRIORITY.size(); role++)
			if (Family.isTool(stack, PRIORITY.get(role)))
				return role;
		return -1;
	}

	static void merge(ItemStack spaxer, List<ItemStack> tools) {
		Map<Enchantment, Integer> out = new LinkedHashMap<>();
		Map<String, Enchantment> byName = new HashMap<>();
		boolean power = false;
		double wear = 0.0D;
		int cost = 0;
		for (ItemStack tool : tools) {
			wear += tool.getMaxDamage() > 0 ? (double) tool.getItemDamage() / tool.getMaxDamage() : 0.0D;
			cost = Math.max(cost, tool.getRepairCost());
			for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(tool).entrySet()) {
				Enchantment enchantment = entry.getKey();
				if (enchantment == null)
					continue;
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
			spaxer.setItemDamage((int) Math.round(wear / tools.size() * spaxer.getMaxDamage()));
	}

	private static String name(Enchantment enchantment) {
		ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
		if (id == null)
			return enchantment.getName();
		return PRIORITY.contains(id.getResourceDomain()) || "spaxers".equals(id.getResourceDomain()) ? id.getResourcePath() : id.toString();
	}

	public static class Factory implements IRecipeFactory {
		@Override
		public IRecipe parse(JsonContext context, JsonObject json) {
			ShapedOreRecipe shaped = ShapedOreRecipe.factory(context, json);
			CraftingHelper.ShapedPrimer primer = new CraftingHelper.ShapedPrimer();
			primer.width = shaped.getRecipeWidth();
			primer.height = shaped.getRecipeHeight();
			primer.mirrored = true;
			primer.input = shaped.getIngredients();
			String group = shaped.getGroup();
			return new FusionRecipe(group.isEmpty() ? null : new ResourceLocation(group), shaped.getRecipeOutput(), primer);
		}
	}
}
