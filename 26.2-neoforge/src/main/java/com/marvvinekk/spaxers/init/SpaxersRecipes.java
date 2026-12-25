package com.marvvinekk.spaxers.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.recipe.FusionRecipe;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersRecipes {
	public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_SERIALIZER, SpaxersMod.MODID);
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapedRecipe>> FUSION = REGISTRY.register("fusion", () -> FusionRecipe.SERIALIZER);

	private SpaxersRecipes() {
	}
}
