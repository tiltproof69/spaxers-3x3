package com.marvvinekk.spaxers;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.bus.api.IEventBus;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.init.SpaxersEnchantments;
import com.marvvinekk.spaxers.init.SpaxersRecipes;
import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.init.SpaxersBlocks;
import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.Family;

@Mod(SpaxersMod.MODID)
public class SpaxersMod {
	public static final String MODID = "spaxers";

	public SpaxersMod(IEventBus modEventBus, ModContainer container) {
		SpaxersItems.REGISTRY.register(modEventBus);
		SpaxersBlocks.REGISTRY.register(modEventBus);
		SpaxersEntities.REGISTRY.register(modEventBus);
		SpaxersRecipes.REGISTRY.register(modEventBus);
		SpaxersTabs.REGISTRY.register(modEventBus);
		SpaxersEnchantments.REGISTRY.register(modEventBus);
		modEventBus.addListener(Family::addPacks);
		container.registerConfig(ModConfig.Type.COMMON, SpaxerConfig.SPEC, "spaxers-common.toml");
	}
}
