package com.marvvinekk.spaxers.item;

import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import net.minecraft.world.World;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.resources.I18n;
import net.minecraft.block.state.IBlockState;

import javax.annotation.Nullable;

import java.util.List;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

import com.google.common.collect.Multimap;

public class EnhancedStickItem extends Item {
	public EnhancedStickItem() {
		setMaxDamage(100);
		setMaxStackSize(1);
		setUnlocalizedName(SpaxersMod.MODID + ".enhanced_stick");
		setRegistryName(SpaxersMod.MODID, "enhanced_stick");
		setCreativeTab(CreativeTabs.MISC);
	}

	@Override
	protected boolean isInCreativeTab(CreativeTabs tab) {
		return SpaxersTabs.TAB != null && !Family.higherLoaded() && (tab == SpaxersTabs.TAB || tab == CreativeTabs.SEARCH);
	}

	@Override
	public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
		Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(slot);
		if (slot == EntityEquipmentSlot.MAINHAND) {
			modifiers.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Item modifier", 2.2D, 0));
			modifiers.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Item modifier", -2.4D, 0));
		}
		return modifiers;
	}

	@Override
	public float getDestroySpeed(ItemStack stack, IBlockState state) {
		return 1.6F;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		super.addInformation(stack, world, tooltip, flag);
		tooltip.add(I18n.format("item.spaxers.enhanced_stick.description"));
	}

	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
		stack.damageItem(1 + MathHelper.getInt(attacker.getRNG(), 1, 3), attacker);
		return true;
	}
}
