package com.marvvinekk.spaxers.item;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.Component;

import java.util.List;

import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.Family;

public class EnhancedStickItem extends Item {
	public EnhancedStickItem() {
		super(new Item.Properties().durability(100).rarity(Rarity.UNCOMMON));
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
		if (slot != EquipmentSlot.MAINHAND)
			return super.getDefaultAttributeModifiers(slot);
		return ImmutableMultimap.<Attribute, AttributeModifier>builder().put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Item modifier", 2.2, AttributeModifier.Operation.ADDITION))
				.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Item modifier", -2.4, AttributeModifier.Operation.ADDITION)).build();
	}

	@Override
	protected boolean allowdedIn(CreativeModeTab tab) {
		return SpaxersTabs.TAB != null && !Family.higherLoaded() && (tab == SpaxersTabs.TAB || tab == CreativeModeTab.TAB_SEARCH);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return 1.6F;
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(new TranslatableComponent("item.spaxers.enhanced_stick.description"));
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.hurtAndBreak(1 + Mth.nextInt(attacker.getRandom(), 1, 3), attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		return true;
	}
}
