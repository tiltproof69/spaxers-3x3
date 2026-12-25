package com.marvvinekk.spaxers.enchantment;

import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Set;

import com.marvvinekk.spaxers.area.Family;

public class FamilyEnchantment extends Enchantment {
	private static final Set<String> POWERS = Set.of("thunderstrike", "whirlwind", "quake");
	private final String name;
	private final boolean shared;
	private final boolean treasure;
	private final int maxLevel;
	private final TagKey<Item> supported;

	public FamilyEnchantment(String name, boolean shared, boolean treasure, int maxLevel, int weight, int anvilCost, TagKey<Item> supported) {
		super(weight >= 10 ? Rarity.COMMON : weight >= 5 ? Rarity.UNCOMMON : weight >= 2 ? Rarity.RARE : Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE, EquipmentSlot.values());
		this.name = name;
		this.shared = shared;
		this.treasure = treasure;
		this.maxLevel = maxLevel;
		this.supported = supported;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public int getMinCost(int level) {
		return base(name) + (level - 1) * 10;
	}

	@Override
	public int getMaxCost(int level) {
		return getMinCost(level) + 50;
	}

	private static int base(String name) {
		switch (name) {
		case "molten_core":
		case "vein_crusher":
		case "timber":
		case "landslide":
			return 15;
		case "seismic_shift":
		case "thunderstrike":
		case "whirlwind":
		case "quake":
			return 25;
		default:
			return 5;
		}
	}

	@Override
	public boolean canEnchant(ItemStack stack) {
		return stack.is(supported);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return stack.is(supported);
	}

	@Override
	public boolean isTreasureOnly() {
		return treasure;
	}

	@Override
	public boolean isDiscoverable() {
		return !shared || Family.isLead();
	}

	@Override
	public boolean isTradeable() {
		return !shared || Family.isLead();
	}

	@Override
	protected boolean checkCompatibility(Enchantment other) {
		if (!super.checkCompatibility(other))
			return false;
		if ("molten_core".equals(name) && other == net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH)
			return false;
		ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(other);
		if (id == null || !Family.isFamily(id.getNamespace()))
			return true;
		return !id.getPath().equals(name) && !(POWERS.contains(name) && POWERS.contains(id.getPath()));
	}
}
