package com.marvvinekk.spaxers.area;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public final class EmptyHand {
	private EmptyHand() {
	}

	public static ItemStack shown(LivingEntity holder, ItemStack stack) {
		return holder != null && WhirlwindEntity.isAway(holder, stack) ? ItemStack.EMPTY : stack;
	}
}
