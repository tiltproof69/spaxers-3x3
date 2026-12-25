package com.marvvinekk.spaxers;

import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.init.SpaxersEnchantments;
import com.marvvinekk.spaxers.init.SpaxersRecipes;
import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.init.SpaxersBlocks;
import com.marvvinekk.spaxers.area.SpaxerConfig;

@Mod(SpaxersMod.MODID)
public class SpaxersMod {
	public static final String MODID = "spaxers";

	public SpaxersMod() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		SpaxerArea.init();
		SpaxersTabs.load();
		SpaxersItems.REGISTRY.register(modEventBus);
		SpaxersBlocks.REGISTRY.register(modEventBus);
		SpaxersEntities.REGISTRY.register(modEventBus);
		SpaxersRecipes.REGISTRY.register(modEventBus);
		SpaxersEnchantments.REGISTRY.register(modEventBus);
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SpaxerConfig.SPEC, "spaxers-common.toml");
	}
}
