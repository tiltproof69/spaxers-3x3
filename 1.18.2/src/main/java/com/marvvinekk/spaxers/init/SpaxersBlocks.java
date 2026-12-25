package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import com.marvvinekk.spaxers.area.SpaxerLightBlock;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, SpaxersMod.MODID);
	public static final RegistryObject<Block> SPAXER_LIGHT = REGISTRY.register("spaxer_light", SpaxerLightBlock::new);

	private SpaxersBlocks() {
	}
}
