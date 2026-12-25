package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.init.Enchantments;
import net.minecraft.enchantment.Enchantment;

import com.marvvinekk.spaxers.enchantment.FamilyEnchantment;
import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class SpaxersEnchantments {
	private SpaxersEnchantments() {
	}

	@SubscribeEvent
	public static void registerEnchantments(RegistryEvent.Register<Enchantment> event) {
		IForgeRegistry<Enchantment> registry = event.getRegistry();
		registry.register(new FamilyEnchantment("seismic_shift", true, true, 1, 5));
		registry.register(new FamilyEnchantment("tunneler", true, false, 2, 5));
		registry.register(new FamilyEnchantment("magnetism", true, false, 1, 5));
		registry.register(new FamilyEnchantment("molten_core", true, false, 1, 2, Enchantments.SILK_TOUCH));
		registry.register(new FamilyEnchantment("radiance", true, false, 1, 5));
	}
}
