package com.marvvinekk.spaxers.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.area.SpaxerLightBlock;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, SpaxersMod.MODID);
	public static final DeferredHolder<Block, Block> SPAXER_LIGHT = REGISTRY.register("spaxer_light", SpaxerLightBlock::new);

	private SpaxersBlocks() {
	}
}
