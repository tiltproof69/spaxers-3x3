package com.marvvinekk.spaxers.init;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersTabs {
	public static CreativeModeTab TAB;

	private SpaxersTabs() {
	}

	public static void register() {
		if (Family.isLead())
			TAB = FabricItemGroupBuilder.build(new ResourceLocation(SpaxersMod.MODID, Family.together() ? "family" : SpaxersMod.MODID), () -> new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get()));
	}

	public static boolean shows(CreativeModeTab tab) {
		String name = tab.getRecipeFolderName();
		return tab == CreativeModeTab.TAB_TOOLS || tab == CreativeModeTab.TAB_SEARCH || name.equals(Family.lead() + "." + Family.lead()) || name.equals(Family.lead() + ".family");
	}
}
