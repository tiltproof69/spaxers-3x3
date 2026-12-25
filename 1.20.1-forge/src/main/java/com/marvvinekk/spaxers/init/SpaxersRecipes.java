package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.recipe.FusionRecipe;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersRecipes {
	public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_SERIALIZER, SpaxersMod.MODID);
	public static final RegistryObject<FusionRecipe.Serializer> FUSION = REGISTRY.register("fusion", FusionRecipe.Serializer::new);

	private SpaxersRecipes() {
	}
}
