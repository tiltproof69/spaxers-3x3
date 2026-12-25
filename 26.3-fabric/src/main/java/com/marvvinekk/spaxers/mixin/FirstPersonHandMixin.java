package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.Minecraft;

import com.marvvinekk.spaxers.area.EmptyHand;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandMixin {
	@ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, require = 0)
	private ItemStack spaxers$emptyHand(ItemStack stack, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTick, float pitch, InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND ? EmptyHand.shown(Minecraft.getInstance().player, stack) : stack;
	}
}
