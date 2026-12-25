package com.marvvinekk.spaxers.area;

import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import java.util.Set;

import com.google.common.collect.ImmutableSet;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class OldIds {
	private static final String BUNDLE = "toolsextension";
	private static final String[][] TOOLS = { { "_hammer", "hammers" }, { "_double_axe", "double_axes" }, { "_spade", "spades" } };
	private static final Set<String> STICKS = ImmutableSet.of("toolsextension", "spades_extension", "double_axes_extension");

	private OldIds() {
	}

	@SubscribeEvent
	public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
		for (RegistryEvent.MissingMappings.Mapping<Item> mapping : event.getAllMappings()) {
			Item item = target(mapping.key);
			if (item != null)
				mapping.remap(item);
		}
	}

	private static Item target(ResourceLocation old) {
		String path = old.getPath();
		if (STICKS.contains(old.getNamespace()) && path.equals("enhanced_stick"))
			return Family.isLead() ? item(SpaxersMod.MODID, path) : null;
		if (!BUNDLE.equals(old.getNamespace()))
			return null;
		if (path.equals("woodenspaxer"))
			path = "wooden_spaxer";
		if (path.endsWith("_spaxer"))
			return item(SpaxersMod.MODID, path);
		for (String[] tool : TOOLS) {
			if (!path.endsWith(tool[0]))
				continue;
			if (Family.active(tool[1]))
				return null;
			Item same = item(tool[1], path);
			return same != null ? same : item(SpaxersMod.MODID, path.substring(0, path.length() - tool[0].length()) + "_spaxer");
		}
		return null;
	}

	private static Item item(String mod, String path) {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(mod, path));
		return item == null || item == Items.AIR ? null : item;
	}
}
