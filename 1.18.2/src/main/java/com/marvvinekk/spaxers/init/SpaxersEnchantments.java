package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import com.marvvinekk.spaxers.enchantment.FamilyEnchantment;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersEnchantments {
	public static final DeferredRegister<Enchantment> REGISTRY = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, SpaxersMod.MODID);
	private static final TagKey<Item> AREA_TOOLS = tag("area_tools");

	static {
		shared("seismic_shift", true, 1, 5, 2);
		shared("tunneler", false, 2, 5, 2);
		shared("magnetism", false, 1, 5, 2);
		shared("molten_core", false, 1, 2, 4);
		shared("radiance", false, 1, 5, 2);
	}

	private SpaxersEnchantments() {
	}

	private static void shared(String name, boolean treasure, int maxLevel, int weight, int anvilCost) {
		REGISTRY.register(name, () -> new FamilyEnchantment(name, true, treasure, maxLevel, weight, anvilCost, AREA_TOOLS));
	}

	private static void own(String name, boolean treasure, int maxLevel, int weight, int anvilCost) {
		REGISTRY.register(name, () -> new FamilyEnchantment(name, false, treasure, maxLevel, weight, anvilCost, tag("enchantable/" + name)));
	}

	private static TagKey<Item> tag(String path) {
		return ItemTags.create(new ResourceLocation("marvvinekk", path));
	}
}
