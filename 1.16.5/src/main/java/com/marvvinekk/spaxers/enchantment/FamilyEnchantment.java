package com.marvvinekk.spaxers.enchantment;

import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.tags.ITag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

import com.google.common.collect.ImmutableSet;

import com.marvvinekk.spaxers.area.Family;

public class FamilyEnchantment extends Enchantment {
	private static final Set<String> POWERS = ImmutableSet.of("thunderstrike", "whirlwind", "quake");
	private final String name;
	private final boolean shared;
	private final boolean treasure;
	private final int maxLevel;
	private final ITag<Item> supported;

	public FamilyEnchantment(String name, boolean shared, boolean treasure, int maxLevel, int weight, int anvilCost, ITag<Item> supported) {
		super(weight >= 10 ? Rarity.COMMON : weight >= 5 ? Rarity.UNCOMMON : weight >= 2 ? Rarity.RARE : Rarity.VERY_RARE, EnchantmentType.BREAKABLE, EquipmentSlotType.values());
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
	public int getMinEnchantability(int level) {
		return base(name) + (level - 1) * 10;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + 50;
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
	public boolean canApply(ItemStack stack) {
		return stack.getItem().isIn(supported);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return stack.getItem().isIn(supported);
	}

	@Override
	public boolean isTreasureEnchantment() {
		return treasure;
	}

	@Override
	public boolean canGenerateInLoot() {
		return !shared || Family.isLead();
	}

	@Override
	public boolean canVillagerTrade() {
		return !shared || Family.isLead();
	}

	@Override
	protected boolean canApplyTogether(Enchantment other) {
		if (!super.canApplyTogether(other))
			return false;
		if ("molten_core".equals(name) && other == net.minecraft.enchantment.Enchantments.SILK_TOUCH)
			return false;
		ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(other);
		if (id == null || !Family.isFamily(id.getNamespace()))
			return true;
		return !id.getPath().equals(name) && !(POWERS.contains(name) && POWERS.contains(id.getPath()));
	}
}
