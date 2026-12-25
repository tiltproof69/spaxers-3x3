package com.marvvinekk.spaxers.area;

import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.enchantment.Enchantment;

public final class EnchantmentCleaner {
	private EnchantmentCleaner() {
	}

	public static void tick(EntityPlayerMP player) {
		InventoryPlayer inventory = player.inventory;
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack.isItemEnchanted() && Family.isAreaTool(stack))
				clean(stack);
		}
	}

	private static void clean(ItemStack stack) {
		NBTTagList list = stack.getEnchantmentTagList();
		boolean lost = false;
		for (int i = list.tagCount() - 1; i >= 0; i--) {
			if (Enchantment.getEnchantmentByID(list.getCompoundTagAt(i).getShort("id")) == null) {
				list.removeTag(i);
				lost = true;
			}
		}
		if (!lost || !list.hasNoTags())
			return;
		NBTTagCompound tag = stack.getTagCompound();
		tag.removeTag("ench");
		if (tag.hasNoTags())
			stack.setTagCompound(null);
	}
}
