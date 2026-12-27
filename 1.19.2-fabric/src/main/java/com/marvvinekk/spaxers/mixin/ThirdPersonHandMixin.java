package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;

import com.marvvinekk.spaxers.area.EmptyHand;

@Mixin(ItemInHandLayer.class)
public abstract class ThirdPersonHandMixin {
	@ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, require = 0)
	private ItemStack spaxers$emptyHand(ItemStack stack, LivingEntity holder, ItemStack held, ItemTransforms.TransformType context, HumanoidArm arm) {
		return arm == holder.getMainArm() ? EmptyHand.shown(holder, stack) : stack;
	}
}
