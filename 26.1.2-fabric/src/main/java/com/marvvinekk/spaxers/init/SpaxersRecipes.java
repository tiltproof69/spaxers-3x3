package com.marvvinekk.spaxers.init;

import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.marvvinekk.spaxers.recipe.FusionRecipe;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersRecipes {
	public static final Supplier<RecipeSerializer<ShapedRecipe>> FUSION = register(BuiltInRegistries.RECIPE_SERIALIZER, "fusion", () -> FusionRecipe.SERIALIZER);

	static {
		RecipeSynchronization.synchronizeRecipeSerializer(FUSION.get());
	}

	private SpaxersRecipes() {
	}

	public static void register() {
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, Identifier.fromNamespaceAndPath(SpaxersMod.MODID, name), factory.get());
		return () -> value;
	}
}
