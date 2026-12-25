package com.marvvinekk.spaxers;

import net.fabricmc.api.ModInitializer;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.init.SpaxersRecipes;
import com.marvvinekk.spaxers.init.SpaxersItems;
import com.marvvinekk.spaxers.init.SpaxersEntities;
import com.marvvinekk.spaxers.init.SpaxersEnchantments;
import com.marvvinekk.spaxers.init.SpaxersBlocks;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.area.SpaxerEvents;
import com.marvvinekk.spaxers.area.SpaxerConfig;

public class SpaxersMod implements ModInitializer {
	public static final String MODID = "spaxers";

	@Override
	public void onInitialize() {
		SpaxerConfig.load();
		SpaxersItems.register();
		SpaxersBlocks.register();
		SpaxersEntities.register();
		SpaxersRecipes.register();
		SpaxersTabs.register();
		SpaxersEnchantments.register();
		Family.addPacks();
		SpaxerEvents.init();
	}
}
