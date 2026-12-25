package com.marvvinekk.spaxers.recipe;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.Level;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistryAccess;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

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
	private static final List<String> PRIORITY = List.of("hammers", "double_axes", "spades");
	private static final List<String> TOOLS = List.of("_hammer", "_double_axe", "_spade");
	private static final Set<String> POWERS = Set.of("thunderstrike", "whirlwind", "quake");
	final ShapedRecipePattern pattern;
	final ItemStack result;

	public FusionRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
		super(group, category, pattern, result, showNotification);
		this.pattern = pattern;
		this.result = result;
	}

	@Override
	public boolean matches(CraftingContainer input, Level level) {
		return SpaxerConfig.FUSION.get() && super.matches(input, level);
	}

	@Override
	public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
		ItemStack spaxer = super.assemble(input, registries);
		List<ItemStack> tools = new ArrayList<>();
		for (ItemStack stack : input.getItems())
			if (role(stack) >= 0)
				tools.add(stack);
		tools.sort(Comparator.comparingInt(FusionRecipe::role));
		merge(spaxer, tools);
		return spaxer;
	}

	private static int role(ItemStack stack) {
		if (stack.isEmpty() || !stack.isDamageableItem())
			return -1;
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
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
			wear += tool.getMaxDamage() > 0 ? (double) tool.getDamageValue() / tool.getMaxDamage() : 0.0D;
			cost = Math.max(cost, tool.getBaseRepairCost());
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
			spaxer.setDamageValue((int) Math.round(wear / tools.size() * spaxer.getMaxDamage()));
	}

	private static String name(Enchantment enchantment) {
		ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
		if (id == null)
			return enchantment.getDescriptionId();
		return PRIORITY.contains(id.getNamespace()) || "spaxers".equals(id.getNamespace()) ? id.getPath() : id.toString();
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SpaxersRecipes.FUSION.get();
	}

	public static class Serializer implements RecipeSerializer<FusionRecipe> {
		private static final Codec<FusionRecipe> CODEC = RecordCodecBuilder.create(i -> i.group(
				ExtraCodecs.strictOptionalField(Codec.STRING, "group", "").forGetter(ShapedRecipe::getGroup),
				CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.EQUIPMENT).forGetter(ShapedRecipe::category),
				ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
				ItemStack.ITEM_WITH_COUNT_CODEC.fieldOf("result").forGetter(r -> r.result),
				ExtraCodecs.strictOptionalField(Codec.BOOL, "show_notification", true).forGetter(ShapedRecipe::showNotification)).apply(i, FusionRecipe::new));

		@Override
		public Codec<FusionRecipe> codec() {
			return CODEC;
		}

		@Override
		public FusionRecipe fromNetwork(FriendlyByteBuf buffer) {
			String group = buffer.readUtf();
			CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
			ShapedRecipePattern pattern = ShapedRecipePattern.fromNetwork(buffer);
			ItemStack result = buffer.readItem();
			return new FusionRecipe(group, category, pattern, result, buffer.readBoolean());
		}

		@Override
		public void toNetwork(FriendlyByteBuf buffer, FusionRecipe recipe) {
			buffer.writeUtf(recipe.getGroup());
			buffer.writeEnum(recipe.category());
			recipe.pattern.toNetwork(buffer);
			buffer.writeItem(recipe.result);
			buffer.writeBoolean(recipe.showNotification());
		}
	}
}
