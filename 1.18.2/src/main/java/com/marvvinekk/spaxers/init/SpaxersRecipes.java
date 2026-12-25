package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import com.marvvinekk.spaxers.recipe.FusionRecipe;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersRecipes {
	public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, SpaxersMod.MODID);
	public static final RegistryObject<FusionRecipe.Serializer> FUSION = REGISTRY.register("fusion", FusionRecipe.Serializer::new);

	private SpaxersRecipes() {
	}
}
