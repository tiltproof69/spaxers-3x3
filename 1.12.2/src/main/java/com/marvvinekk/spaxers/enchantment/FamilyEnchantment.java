package com.marvvinekk.spaxers.enchantment;

import net.minecraftforge.fml.common.registry.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.enchantment.Enchantment;

import java.util.Set;
import java.util.List;
import java.util.Arrays;

import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

import com.google.common.collect.ImmutableSet;

public class FamilyEnchantment extends Enchantment {
	private static final Set<String> POWERS = ImmutableSet.of("thunderstrike", "whirlwind", "quake");
	private final String name;
	private final boolean shared;
	private final boolean treasure;
	private final int maxLevel;
	private final List<Enchantment> alsoIncompatible;

	public FamilyEnchantment(String name, boolean shared, boolean treasure, int maxLevel, int weight, Enchantment... alsoIncompatible) {
		super(weight >= 10 ? Rarity.COMMON : weight >= 5 ? Rarity.UNCOMMON : weight >= 2 ? Rarity.RARE : Rarity.VERY_RARE, EnumEnchantmentType.BREAKABLE, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
		this.name = name;
		this.shared = shared;
		this.treasure = treasure;
		this.maxLevel = maxLevel;
		this.alsoIncompatible = Arrays.asList(alsoIncompatible);
		setName(SpaxersMod.MODID + "." + name);
		setRegistryName(SpaxersMod.MODID, name);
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
		return Family.supports(name, stack);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return offered() && Family.supports(name, stack);
	}

	@Override
	public boolean isAllowedOnBooks() {
		return offered();
	}

	@Override
	public boolean isTreasureEnchantment() {
		return treasure;
	}

	private boolean offered() {
		return !shared || Family.isLead();
	}

	@Override
	protected boolean canApplyTogether(Enchantment other) {
		if (!super.canApplyTogether(other) || alsoIncompatible.contains(other))
			return false;
		ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(other);
		if (id == null || !Family.isFamily(id.getResourceDomain()))
			return true;
		return !id.getResourcePath().equals(name) && !(POWERS.contains(name) && POWERS.contains(id.getResourcePath()));
	}
}
