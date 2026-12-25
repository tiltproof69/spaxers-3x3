package com.marvvinekk.spaxers.item;

import net.minecraft.block.BlockState;
import net.minecraft.world.World;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.Family;

public class EnhancedStickItem extends Item {
	public EnhancedStickItem() {
		super(new Item.Properties().maxDamage(100).rarity(Rarity.UNCOMMON));
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlotType slot) {
		if (slot != EquipmentSlotType.MAINHAND)
			return super.getAttributeModifiers(slot);
		return ImmutableMultimap.<Attribute, AttributeModifier>builder().put(Attributes.ATTACK_DAMAGE, new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Item modifier", 2.2, AttributeModifier.Operation.ADDITION))
				.put(Attributes.ATTACK_SPEED, new AttributeModifier(ATTACK_SPEED_MODIFIER, "Item modifier", -2.4, AttributeModifier.Operation.ADDITION)).build();
	}

	@Override
	protected boolean isInGroup(ItemGroup tab) {
		return SpaxersTabs.TAB != null && !Family.higherLoaded() && (tab == SpaxersTabs.TAB || tab == ItemGroup.SEARCH);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return 1.6F;
	}

	@Override
	public void addInformation(ItemStack stack, World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
		super.addInformation(stack, level, tooltip, flag);
		tooltip.add(new TranslationTextComponent("item.spaxers.enhanced_stick.description"));
	}

	@Override
	public boolean hitEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.damageItem(1 + MathHelper.nextInt(attacker.getRNG(), 1, 3), attacker, e -> e.sendBreakAnimation(EquipmentSlotType.MAINHAND));
		return true;
	}
}
