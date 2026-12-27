package com.marvvinekk.spaxers.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.LivingEntity;

import com.marvvinekk.spaxers.item.SpaxerItem;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "canDisableShield", at = @At("HEAD"), cancellable = true)
	private void spaxers$disablesShield(CallbackInfoReturnable<Boolean> cir) {
		if (((LivingEntity) (Object) this).getMainHandItem().getItem() instanceof SpaxerItem)
			cir.setReturnValue(true);
	}
}
