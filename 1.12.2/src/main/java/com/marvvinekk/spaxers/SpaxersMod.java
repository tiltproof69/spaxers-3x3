package com.marvvinekk.spaxers;

import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.item.ItemStack;

import com.marvvinekk.spaxers.init.SpaxersItems;

@Mod(modid = SpaxersMod.MODID, name = "Spaxers 3x3!", version = SpaxersMod.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class SpaxersMod {
	public static final String MODID = "spaxers";
	public static final String VERSION = "2.3";

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		OreDictionary.registerOre("es", new ItemStack(SpaxersItems.ENHANCED_STICK, 1, OreDictionary.WILDCARD_VALUE));
	}
}
