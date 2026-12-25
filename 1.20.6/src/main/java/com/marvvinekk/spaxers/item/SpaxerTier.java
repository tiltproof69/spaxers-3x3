package com.marvvinekk.spaxers.item;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Items;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;

import java.util.function.Supplier;

public enum SpaxerTier {
	WOODEN("wooden", false, 130, 1.5F, 4.5F, 15, BlockTags.INCORRECT_FOR_WOODEN_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
	STONE("stone", false, 288, 3.0F, 6.0F, 5, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(ItemTags.STONE_TOOL_MATERIALS)),
	COPPER("copper", false, 418, 3.75F, 6.0F, 18, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(Items.COPPER_INGOT)),
	GOLDEN("golden", false, 70, 9.0F, 4.5F, 22, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(Items.GOLD_INGOT)),
	IRON("iron", false, 550, 4.5F, 6.5F, 14, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(Items.IRON_INGOT)),
	DIAMOND("diamond", false, 3434, 6.0F, 7.0F, 10, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(Items.DIAMOND)),
	NETHERITE("netherite", false, 4468, 7.0F, 8.0F, 15, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(Items.NETHERITE_INGOT)),
	ENHANCED_WOODEN("wooden", true, 154, 2.5F, 5.5F, 17, BlockTags.INCORRECT_FOR_WOODEN_TOOL, () -> Ingredient.of(ItemTags.PLANKS)),
	ENHANCED_STONE("stone", true, 340, 4.5F, 7.0F, 7, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(ItemTags.STONE_TOOL_MATERIALS)),
	ENHANCED_COPPER("copper", true, 468, 5.5F, 7.0F, 20, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(Items.COPPER_INGOT)),
	ENHANCED_GOLDEN("golden", true, 84, 12.5F, 5.5F, 24, BlockTags.INCORRECT_FOR_STONE_TOOL, () -> Ingredient.of(Items.GOLD_INGOT)),
	ENHANCED_IRON("iron", true, 650, 6.5F, 7.5F, 16, BlockTags.INCORRECT_FOR_IRON_TOOL, () -> Ingredient.of(Items.IRON_INGOT)),
	ENHANCED_DIAMOND("diamond", true, 4058, 8.5F, 8.0F, 12, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, () -> Ingredient.of(Items.DIAMOND)),
	ENHANCED_NETHERITE("netherite", true, 5280, 9.5F, 9.0F, 17, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, () -> Ingredient.of(Items.NETHERITE_INGOT));

	public static final float ATTACK_SPEED = -3.1F;
	private final String material;
	private final boolean enhanced;
	private final float attackDamage;
	private final Tier tier;

	SpaxerTier(String material, boolean enhanced, int uses, float speed, float attackDamage, int enchantability, TagKey<Block> incorrect, Supplier<Ingredient> repair) {
		this.material = material;
		this.enhanced = enhanced;
		this.attackDamage = attackDamage;
		this.tier = new Tier() {
			@Override
			public int getUses() {
				return uses;
			}

			@Override
			public float getSpeed() {
				return speed;
			}

			@Override
			public float getAttackDamageBonus() {
				return 0;
			}

			@Override
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return incorrect;
			}

			@Override
			public int getEnchantmentValue() {
				return enchantability;
			}

			@Override
			public Ingredient getRepairIngredient() {
				return repair.get();
			}
		};
	}

	public String id() {
		return (enhanced ? "enhanced_" : "") + material + "_spaxer";
	}

	public Tier tier() {
		return tier;
	}

	public float attackDamage() {
		return attackDamage;
	}

	public boolean fireResistant() {
		return "netherite".equals(material);
	}
}
