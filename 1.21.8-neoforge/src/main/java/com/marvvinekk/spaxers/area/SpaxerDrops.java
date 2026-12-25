package com.marvvinekk.spaxers.area;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.TickTask;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;

import java.util.Set;
import java.util.Optional;
import java.util.HashSet;
import java.util.Collection;

public final class SpaxerDrops {
	private SpaxerDrops() {
	}

	public static void afterBreak(ServerLevel level, ServerPlayer player, ItemStack tool, BlockPos origin, Collection<BlockPos> area, boolean container) {
		boolean smelt = !container && SpaxerArea.level(tool, "molten_core") > 0;
		boolean magnet = SpaxerArea.level(tool, "magnetism") > 0;
		if (!smelt && !magnet)
			return;
		AABB box = new AABB(origin);
		for (BlockPos pos : area)
			box = box.minmax(new AABB(pos));
		AABB bounds = box.inflate(1.0D);
		Set<Integer> known = new HashSet<>();
		for (Entity e : level.getEntitiesOfClass(Entity.class, bounds, e -> e instanceof ItemEntity || e instanceof ExperienceOrb))
			known.add(e.getId());
		MinecraftServer server = level.getServer();
		server.schedule(new TickTask(server.getTickCount(), () -> collect(level, player, bounds, known, smelt, magnet)));
	}

	private static void collect(ServerLevel level, ServerPlayer player, AABB bounds, Set<Integer> known, boolean smelt, boolean magnet) {
		boolean smelted = false;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, bounds, e -> e.isAlive() && !known.contains(e.getId()) && !thrown(e))) {
			if (smelt)
				smelted |= smelt(level, item);
			if (magnet && player.isAlive() && player.level() == level)
				pull(item, player);
		}
		if (smelted)
			level.playSound(null, bounds.getCenter().x, bounds.getCenter().y, bounds.getCenter().z, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.35F, 1.4F);
		if (magnet && player.isAlive() && player.level() == level)
			for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, bounds, e -> e.isAlive() && !known.contains(e.getId())))
				pull(orb, player);
	}

	private static boolean thrown(ItemEntity item) {
		if (item.getOwner() == null)
			return false;
		TagValueOutput tag = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, item.registryAccess());
		item.saveWithoutId(tag);
		return tag.buildResult().getShortOr("PickupDelay", (short) 0) > 10;
	}

	private static boolean smelt(ServerLevel level, ItemEntity item) {
		ItemStack stack = item.getItem();
		SingleRecipeInput input = new SingleRecipeInput(stack);
		Optional<SmeltingRecipe> recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level).map(RecipeHolder::value);
		if (recipe.isEmpty())
			return false;
		ItemStack result = recipe.get().assemble(input, level.registryAccess());
		if (result.isEmpty())
			return false;
		int count = stack.getCount();
		ItemStack smelted = result.copy();
		smelted.setCount(Math.min(smelted.getMaxStackSize(), result.getCount() * count));
		item.setItem(smelted);
		float xp = recipe.get().experience() * count;
		int orbs = Mth.floor(xp);
		if (level.random.nextFloat() < xp - orbs)
			orbs++;
		if (orbs > 0)
			ExperienceOrb.award(level, item.position(), orbs);
		level.sendParticles(ParticleTypes.FLAME, item.getX(), item.getY() + 0.25D, item.getZ(), 5, 0.15D, 0.15D, 0.15D, 0.01D);
		return true;
	}

	private static void pull(Entity entity, ServerPlayer player) {
		entity.setPos(player.getX(), player.getY() + 0.1D, player.getZ());
		entity.setDeltaMovement(Vec3.ZERO);
		if (entity instanceof ItemEntity item)
			item.setNoPickUpDelay();
	}
}
