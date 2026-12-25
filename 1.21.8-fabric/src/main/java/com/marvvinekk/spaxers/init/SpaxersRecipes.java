package com.marvvinekk.spaxers.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;


import com.marvvinekk.spaxers.recipe.FusionRecipe;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersRecipes {
	public static final Supplier<FusionRecipe.Serializer> FUSION = register(BuiltInRegistries.RECIPE_SERIALIZER, "fusion", FusionRecipe.Serializer::new);

	private SpaxersRecipes() {
	}

	public static void register() {
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, name), factory.get());
		return () -> value;
	}
}
