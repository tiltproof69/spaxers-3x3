package com.marvvinekk.spaxers.init;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;

import com.marvvinekk.spaxers.item.SpaxerTier;
import com.marvvinekk.spaxers.area.Family;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersTabs {
	public static ItemGroup TAB;

	private SpaxersTabs() {
	}

	public static void load() {
		if (Family.isLead())
			TAB = new ItemGroup(SpaxersMod.MODID + "." + SpaxersMod.MODID) {
				@Override
				public ItemStack createIcon() {
					return new ItemStack(SpaxersItems.SPAXERS.get(SpaxerTier.ENHANCED_IRON).get());
				}

				@Override
				public ITextComponent getGroupName() {
					return new TranslationTextComponent(Family.together() ? "item_group.spaxers.family" : "item_group.spaxers.spaxers");
				}
			};
	}

	public static boolean shows(ItemGroup tab) {
		return tab == ItemGroup.TOOLS || tab == ItemGroup.SEARCH || tab.getPath().equals(Family.lead() + "." + Family.lead());
	}
}
