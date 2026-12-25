package com.marvvinekk.spaxers.item;

import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.common.util.EnumHelper;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;

public enum SpaxerTier {
	WOODEN("wooden", false, 130, 1.5F, 4.5F, 15, 0),
	STONE("stone", false, 288, 3.0F, 6.0F, 5, 1),
	GOLDEN("golden", false, 70, 9.0F, 4.5F, 22, 1),
	IRON("iron", false, 550, 4.5F, 6.5F, 14, 2),
	DIAMOND("diamond", false, 3434, 6.0F, 7.0F, 10, 3),
	ENHANCED_WOODEN("wooden", true, 154, 2.5F, 5.5F, 17, 0),
	ENHANCED_STONE("stone", true, 340, 4.5F, 7.0F, 7, 1),
	ENHANCED_GOLDEN("golden", true, 84, 12.5F, 5.5F, 24, 1),
	ENHANCED_IRON("iron", true, 650, 6.5F, 7.5F, 16, 2),
	ENHANCED_DIAMOND("diamond", true, 4058, 8.5F, 8.0F, 12, 3);

	public static final float ATTACK_SPEED = -3.1F;
	private final String material;
	private final boolean enhanced;
	private final float attackDamage;
	private final Item.ToolMaterial tier;

	SpaxerTier(String material, boolean enhanced, int uses, float speed, float attackDamage, int enchantability, int harvestLevel) {
		this.material = material;
		this.enhanced = enhanced;
		this.attackDamage = attackDamage;
		this.tier = EnumHelper.addToolMaterial("SPAXERS_" + name(), harvestLevel, uses, speed, 0.0F, enchantability);
	}

	public String id() {
		return (enhanced ? "enhanced_" : "") + material + "_spaxer";
	}

	public Item.ToolMaterial tier() {
		if (tier.getRepairItemStack().isEmpty())
			tier.setRepairItem(repair());
		return tier;
	}

	private ItemStack repair() {
		switch (material) {
			case "wooden" :
				return new ItemStack(Blocks.PLANKS, 1, OreDictionary.WILDCARD_VALUE);
			case "stone" :
				return new ItemStack(Blocks.COBBLESTONE);
			case "golden" :
				return new ItemStack(Items.GOLD_INGOT);
			case "iron" :
				return new ItemStack(Items.IRON_INGOT);
			default :
				return new ItemStack(Items.DIAMOND);
		}
	}

	public float attackDamage() {
		return attackDamage;
	}
}
