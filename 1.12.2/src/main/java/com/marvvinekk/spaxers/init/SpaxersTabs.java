package com.marvvinekk.spaxers.init;

import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import net.minecraft.item.ItemStack;
import net.minecraft.creativetab.CreativeTabs;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersTabs {
	public static CreativeTabs TAB;

	private SpaxersTabs() {
	}

	public static void load() {
		if (TAB == null && Family.isLead())
			TAB = new CreativeTabs(Family.tabLabel(SpaxersMod.MODID)) {
				@Override
				@SideOnly(Side.CLIENT)
				public ItemStack getTabIconItem() {
					return new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON));
				}

				@Override
				@SideOnly(Side.CLIENT)
				public String getTranslatedTabLabel() {
					return Family.together() ? "item_group.spaxers.family" : super.getTranslatedTabLabel();
				}
			};
	}

	public static boolean shows(CreativeTabs tab) {
		return tab == CreativeTabs.TOOLS || tab == CreativeTabs.SEARCH || tab.getTabLabel().equals(Family.tabLabel(Family.lead()));
	}
}
