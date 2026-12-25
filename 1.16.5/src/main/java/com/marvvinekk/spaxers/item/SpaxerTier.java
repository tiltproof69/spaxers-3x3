package com.marvvinekk.spaxers.item;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Items;
import net.minecraft.tags.ItemTags;

import java.util.function.Supplier;

public enum SpaxerTier {
	WOODEN("wooden", false, 130, 1.5F, 4.5F, 15, 0, () -> Ingredient.fromTag(ItemTags.PLANKS)),
	STONE("stone", false, 288, 3.0F, 6.0F, 5, 1, () -> Ingredient.fromTag(ItemTags.STONE_TOOL_MATERIALS)),
	GOLDEN("golden", false, 70, 9.0F, 4.5F, 22, 1, () -> Ingredient.fromItems(Items.GOLD_INGOT)),
	IRON("iron", false, 550, 4.5F, 6.5F, 14, 2, () -> Ingredient.fromItems(Items.IRON_INGOT)),
	DIAMOND("diamond", false, 3434, 6.0F, 7.0F, 10, 3, () -> Ingredient.fromItems(Items.DIAMOND)),
	NETHERITE("netherite", false, 4468, 7.0F, 8.0F, 15, 4, () -> Ingredient.fromItems(Items.NETHERITE_INGOT)),
	ENHANCED_WOODEN("wooden", true, 154, 2.5F, 5.5F, 17, 0, () -> Ingredient.fromTag(ItemTags.PLANKS)),
	ENHANCED_STONE("stone", true, 340, 4.5F, 7.0F, 7, 1, () -> Ingredient.fromTag(ItemTags.STONE_TOOL_MATERIALS)),
	ENHANCED_GOLDEN("golden", true, 84, 12.5F, 5.5F, 24, 1, () -> Ingredient.fromItems(Items.GOLD_INGOT)),
	ENHANCED_IRON("iron", true, 650, 6.5F, 7.5F, 16, 2, () -> Ingredient.fromItems(Items.IRON_INGOT)),
	ENHANCED_DIAMOND("diamond", true, 4058, 8.5F, 8.0F, 12, 3, () -> Ingredient.fromItems(Items.DIAMOND)),
	ENHANCED_NETHERITE("netherite", true, 5280, 9.5F, 9.0F, 17, 4, () -> Ingredient.fromItems(Items.NETHERITE_INGOT));

	public static final float ATTACK_SPEED = -3.1F;
	private final String material;
	private final boolean enhanced;
	private final float attackDamage;
	private final IItemTier tier;

	SpaxerTier(String material, boolean enhanced, int uses, float speed, float attackDamage, int enchantability, int harvestLevel, Supplier<Ingredient> repair) {
		this.material = material;
		this.enhanced = enhanced;
		this.attackDamage = attackDamage;
		this.tier = new IItemTier() {
			@Override
			public int getMaxUses() {
				return uses;
			}

			@Override
			public float getEfficiency() {
				return speed;
			}

			@Override
			public float getAttackDamage() {
				return 0;
			}

			@Override
			public int getHarvestLevel() {
				return harvestLevel;
			}

			@Override
			public int getEnchantability() {
				return enchantability;
			}

			@Override
			public Ingredient getRepairMaterial() {
				return repair.get();
			}
		};
	}

	public String id() {
		return (enhanced ? "enhanced_" : "") + material + "_spaxer";
	}

	public int oldUses() {
		switch (this) {
		case WOODEN:
			return 196;
		case STONE:
			return 434;
		case GOLDEN:
			return 107;
		case IRON:
			return 829;
		case DIAMOND:
			return 5174;
		case NETHERITE:
			return 6732;
		default:
			return 0;
		}
	}

	public IItemTier tier() {
		return tier;
	}

	public float attackDamage() {
		return attackDamage;
	}

	public boolean fireResistant() {
		return "netherite".equals(material);
	}
}
