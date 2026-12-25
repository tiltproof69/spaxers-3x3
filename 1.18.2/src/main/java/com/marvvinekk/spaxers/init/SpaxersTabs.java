package com.marvvinekk.spaxers.init;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.Component;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersTabs {
	public static CreativeModeTab TAB;

	private SpaxersTabs() {
	}

	public static void load() {
		if (Family.isLead())
			TAB = new CreativeModeTab(SpaxersMod.MODID + "." + SpaxersMod.MODID) {
				@Override
				public ItemStack makeIcon() {
					return new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get());
				}

				@Override
				public Component getDisplayName() {
					return new TranslatableComponent(Family.together() ? "item_group.spaxers.family" : "item_group.spaxers.spaxers");
				}
			};
	}

	public static boolean shows(CreativeModeTab tab) {
		return tab == CreativeModeTab.TAB_TOOLS || tab == CreativeModeTab.TAB_SEARCH || tab.getRecipeFolderName().equals(Family.lead() + "." + Family.lead());
	}
}
