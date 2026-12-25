package com.marvvinekk.spaxers.area;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.Entity;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class SpaxerDrops {
	private SpaxerDrops() {
	}

	public static void afterBreak(WorldServer world, EntityPlayerMP player, ItemStack tool, BlockPos origin, Collection<BlockPos> area, boolean container) {
		boolean smelt = !container && SpaxerArea.level(tool, "molten_core") > 0;
		boolean magnet = SpaxerArea.level(tool, "magnetism") > 0;
		if (!smelt && !magnet)
			return;
		AxisAlignedBB box = new AxisAlignedBB(origin);
		for (BlockPos pos : area)
			box = box.union(new AxisAlignedBB(pos));
		AxisAlignedBB bounds = box.grow(1.0D);
		Set<Integer> known = new HashSet<>();
		for (Entity e : world.getEntitiesWithinAABB(Entity.class, bounds, e -> e instanceof EntityItem || e instanceof EntityXPOrb))
			known.add(e.getEntityId());
		SpaxerEvents.later(() -> collect(world, player, bounds, known, smelt, magnet));
	}

	private static void collect(WorldServer world, EntityPlayerMP player, AxisAlignedBB bounds, Set<Integer> known, boolean smelt, boolean magnet) {
		boolean smelted = false;
		for (EntityItem item : world.getEntitiesWithinAABB(EntityItem.class, bounds, e -> e != null && e.isEntityAlive() && !known.contains(e.getEntityId()) && !thrown(e))) {
			if (smelt)
				smelted |= smelt(world, item);
			if (magnet && player.isEntityAlive() && player.world == world)
				pull(item, player);
		}
		if (smelted)
			world.playSound(null, (bounds.minX + bounds.maxX) / 2.0D, (bounds.minY + bounds.maxY) / 2.0D, (bounds.minZ + bounds.maxZ) / 2.0D, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.35F, 1.4F);
		if (magnet && player.isEntityAlive() && player.world == world)
			for (EntityXPOrb orb : world.getEntitiesWithinAABB(EntityXPOrb.class, bounds, e -> e != null && e.isEntityAlive() && !known.contains(e.getEntityId())))
				pull(orb, player);
	}

	private static boolean thrown(EntityItem item) {
		if (item.getThrower() == null && item.getOwner() == null)
			return false;
		NBTTagCompound tag = new NBTTagCompound();
		item.writeEntityToNBT(tag);
		int delay = tag.getShort("PickupDelay");
		return item.getThrower() != null && delay > 10 || item.getOwner() != null && delay == 0;
	}

	private static boolean smelt(WorldServer world, EntityItem item) {
		ItemStack stack = item.getItem();
		ItemStack result = FurnaceRecipes.instance().getSmeltingResult(stack);
		if (result.isEmpty())
			return false;
		int count = stack.getCount();
		ItemStack smelted = result.copy();
		smelted.setCount(Math.min(smelted.getMaxStackSize(), result.getCount() * count));
		item.setItem(smelted);
		float xp = FurnaceRecipes.instance().getSmeltingExperience(result) * count;
		int orbs = MathHelper.floor(xp);
		if (world.rand.nextFloat() < xp - orbs)
			orbs++;
		while (orbs > 0) {
			int split = EntityXPOrb.getXPSplit(orbs);
			orbs -= split;
			world.spawnEntity(new EntityXPOrb(world, item.posX, item.posY, item.posZ, split));
		}
		world.spawnParticle(EnumParticleTypes.FLAME, item.posX, item.posY + 0.25D, item.posZ, 5, 0.15D, 0.15D, 0.15D, 0.01D);
		return true;
	}

	private static void pull(Entity entity, EntityPlayerMP player) {
		entity.setPosition(player.posX, player.posY + 0.1D, player.posZ);
		entity.motionX = 0.0D;
		entity.motionY = 0.0D;
		entity.motionZ = 0.0D;
		if (entity instanceof EntityItem)
			((EntityItem) entity).setNoPickupDelay();
	}
}
