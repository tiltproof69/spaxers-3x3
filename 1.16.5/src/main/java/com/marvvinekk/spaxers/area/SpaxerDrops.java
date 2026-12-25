package com.marvvinekk.spaxers.area;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.concurrent.TickDelayedTask;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.Entity;

import java.util.Optional;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class SpaxerDrops {
	private SpaxerDrops() {
	}

	public static void afterBreak(ServerWorld world, ServerPlayerEntity player, ItemStack tool, BlockPos origin, Collection<BlockPos> area, boolean container) {
		boolean smelt = !container && SpaxerArea.level(tool, "molten_core") > 0;
		boolean magnet = SpaxerArea.level(tool, "magnetism") > 0;
		if (!smelt && !magnet)
			return;
		AxisAlignedBB box = new AxisAlignedBB(origin);
		for (BlockPos pos : area)
			box = box.union(new AxisAlignedBB(pos));
		AxisAlignedBB bounds = box.grow(1.0D);
		Set<Integer> known = new HashSet<>();
		for (Entity e : world.getEntitiesWithinAABB(Entity.class, bounds, e -> e instanceof ItemEntity || e instanceof ExperienceOrbEntity))
			known.add(e.getEntityId());
		MinecraftServer server = world.getServer();
		server.enqueue(new TickDelayedTask(server.getTickCounter(), () -> collect(world, player, bounds, known, smelt, magnet)));
	}

	private static void collect(ServerWorld world, ServerPlayerEntity player, AxisAlignedBB bounds, Set<Integer> known, boolean smelt, boolean magnet) {
		boolean smelted = false;
		for (ItemEntity item : world.getEntitiesWithinAABB(ItemEntity.class, bounds, e -> e.isAlive() && !known.contains(e.getEntityId()) && !thrown(e))) {
			if (smelt)
				smelted |= smelt(world, item);
			if (magnet && player.isAlive() && player.world == world)
				pull(item, player);
		}
		if (smelted)
			world.playSound(null, bounds.getCenter().x, bounds.getCenter().y, bounds.getCenter().z, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.35F, 1.4F);
		if (magnet && player.isAlive() && player.world == world)
			for (ExperienceOrbEntity orb : world.getEntitiesWithinAABB(ExperienceOrbEntity.class, bounds, e -> e.isAlive() && !known.contains(e.getEntityId())))
				pull(orb, player);
	}

	private static boolean thrown(ItemEntity item) {
		if (item.getThrowerId() == null && item.getOwnerId() == null)
			return false;
		CompoundNBT tag = new CompoundNBT();
		item.writeAdditional(tag);
		int delay = tag.getShort("PickupDelay");
		return item.getThrowerId() != null && delay > 10 || item.getOwnerId() != null && delay == 0;
	}

	private static boolean smelt(ServerWorld world, ItemEntity item) {
		ItemStack stack = item.getItem();
		Optional<FurnaceRecipe> recipe = world.getRecipeManager().getRecipe(IRecipeType.SMELTING, new Inventory(stack), world);
		if (!recipe.isPresent())
			return false;
		ItemStack result = recipe.get().getRecipeOutput();
		if (result.isEmpty())
			return false;
		int count = stack.getCount();
		ItemStack smelted = result.copy();
		smelted.setCount(Math.min(smelted.getMaxStackSize(), result.getCount() * count));
		item.setItem(smelted);
		float xp = recipe.get().getExperience() * count;
		int orbs = MathHelper.floor(xp);
		if (world.rand.nextFloat() < xp - orbs)
			orbs++;
		while (orbs > 0) {
			int split = ExperienceOrbEntity.getXPSplit(orbs);
			orbs -= split;
			world.addEntity(new ExperienceOrbEntity(world, item.getPosX(), item.getPosY(), item.getPosZ(), split));
		}
		world.spawnParticle(ParticleTypes.FLAME, item.getPosX(), item.getPosY() + 0.25D, item.getPosZ(), 5, 0.15D, 0.15D, 0.15D, 0.01D);
		return true;
	}

	private static void pull(Entity entity, ServerPlayerEntity player) {
		entity.setPosition(player.getPosX(), player.getPosY() + 0.1D, player.getPosZ());
		entity.setMotion(Vector3d.ZERO);
		if (entity instanceof ItemEntity)
			((ItemEntity) entity).setNoPickupDelay();
	}
}
