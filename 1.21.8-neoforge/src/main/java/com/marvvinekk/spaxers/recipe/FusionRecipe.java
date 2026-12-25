package com.marvvinekk.spaxers.recipe;

import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.util.Set;
import java.util.Map;
import java.util.List;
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
	public boolean matches(CraftingInput input, Level level) {
		return SpaxerConfig.FUSION.get() && super.matches(input, level);
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		ItemStack spaxer = super.assemble(input, registries);
		List<ItemStack> tools = new ArrayList<>();
		for (ItemStack stack : input.items())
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
		ItemEnchantments.Mutable out = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		Map<String, Holder<Enchantment>> byName = new HashMap<>();
		boolean power = false;
		double wear = 0.0D;
		int cost = 0;
		for (ItemStack tool : tools) {
			wear += tool.getMaxDamage() > 0 ? (double) tool.getDamageValue() / tool.getMaxDamage() : 0.0D;
			cost = Math.max(cost, tool.getOrDefault(DataComponents.REPAIR_COST, 0));
			for (Object2IntMap.Entry<Holder<Enchantment>> entry : tool.getEnchantments().entrySet()) {
				Holder<Enchantment> enchantment = entry.getKey();
				String name = name(enchantment);
				Holder<Enchantment> same = byName.get(name);
				if (same != null) {
					out.upgrade(same, entry.getIntValue());
					continue;
				}
				if (!enchantment.is(EnchantmentTags.CURSE)) {
					if (POWERS.contains(name) && power)
						continue;
					boolean compatible = true;
					for (Holder<Enchantment> existing : out.keySet())
						compatible &= existing.is(EnchantmentTags.CURSE) || Enchantment.areCompatible(existing, enchantment);
					if (!compatible)
						continue;
				}
				out.set(enchantment, entry.getIntValue());
				byName.put(name, enchantment);
				power |= POWERS.contains(name);
			}
		}
		EnchantmentHelper.setEnchantments(spaxer, out.toImmutable());
		if (cost > 0)
			spaxer.set(DataComponents.REPAIR_COST, cost);
		if (!tools.isEmpty())
			spaxer.setDamageValue((int) Math.round(wear / tools.size() * spaxer.getMaxDamage()));
	}

	private static String name(Holder<Enchantment> enchantment) {
		ResourceLocation id = enchantment.unwrapKey().map(ResourceKey::location).orElse(null);
		if (id == null)
			return enchantment.toString();
		return PRIORITY.contains(id.getNamespace()) || "spaxers".equals(id.getNamespace()) ? id.getPath() : id.toString();
	}

	@Override
	public RecipeSerializer<? extends ShapedRecipe> getSerializer() {
		return SpaxersRecipes.FUSION.get();
	}

	public static class Serializer implements RecipeSerializer<FusionRecipe> {
		private static final MapCodec<FusionRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::group),
				CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.EQUIPMENT).forGetter(ShapedRecipe::category),
				ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result),
				Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification)).apply(i, FusionRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, FusionRecipe> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, ShapedRecipe::group,
				CraftingBookCategory.STREAM_CODEC, ShapedRecipe::category,
				ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
				ItemStack.STREAM_CODEC, r -> r.result,
				ByteBufCodecs.BOOL, ShapedRecipe::showNotification,
				FusionRecipe::new);

		@Override
		public MapCodec<FusionRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FusionRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
