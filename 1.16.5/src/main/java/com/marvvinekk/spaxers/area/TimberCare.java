package com.marvvinekk.spaxers.area;

import net.minecraft.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Deque;
import java.util.Collections;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class TimberCare {
	private static final int DELAY = 20;
	private static final int MAX_LEAVES = 2048;
	private static final Map<RegistryKey<World>, List<Job>> PENDING = new HashMap<>();

	private static final class Job {
		final long due;
		final Set<BlockPos> leaves;
		final List<BlockPos> stumps;
		final Block sapling;

		Job(long due, Set<BlockPos> leaves, List<BlockPos> stumps, Block sapling) {
			this.due = due;
			this.leaves = leaves;
			this.stumps = stumps;
			this.sapling = sapling;
		}
	}

	private TimberCare() {
	}

	public static void felled(ServerWorld level, ServerPlayerEntity player, BlockPos origin, Set<BlockPos> logs, BlockState chopped) {
		boolean leaves = SpaxerConfig.TIMBER_FAST_LEAVES.get(), replant = SpaxerConfig.TIMBER_REPLANT.get();
		if (logs.isEmpty() || !(leaves || replant))
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.toImmutable());
		PENDING.computeIfAbsent(level.getDimensionKey(), k -> new ArrayList<>()).add(new Job(level.getGameTime() + DELAY, leaves ? treeLeaves(level, felled) : Collections.<BlockPos>emptySet(),
				replant ? stumps(level, felled) : Collections.<BlockPos>emptyList(), replant ? sapling(chopped.getBlock()) : null));
	}

	public static void keepSoil(ServerWorld level, Set<BlockPos> area, BlockPos origin, Set<BlockPos> logs) {
		if (logs.isEmpty() || !SpaxerConfig.TIMBER_REPLANT.get())
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.toImmutable());
		for (BlockPos stump : stumps(level, felled))
			area.remove(stump.down());
	}

	@SubscribeEvent
	public static void onLevelTick(TickEvent.WorldTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.world instanceof ServerWorld)
			tick((ServerWorld) event.world);
	}

	@SubscribeEvent
	public static void onServerStopped(FMLServerStoppedEvent event) {
		PENDING.clear();
	}

	private static void tick(ServerWorld level) {
		List<Job> jobs = PENDING.get(level.getDimensionKey());
		if (jobs == null)
			return;
		jobs.removeIf(job -> {
			if (level.getGameTime() < job.due)
				return false;
			dropLeaves(level, job.leaves);
			if (job.sapling != null)
				replant(level, job.stumps, job.sapling);
			return true;
		});
		if (jobs.isEmpty())
			PENDING.remove(level.getDimensionKey());
	}

	private static Set<BlockPos> treeLeaves(ServerWorld level, Set<BlockPos> felled) {
		Map<BlockPos, Integer> steps = new HashMap<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		for (BlockPos log : felled) {
			steps.put(log, 0);
			queue.add(log);
		}
		Set<BlockPos> leaves = new HashSet<>();
		while (!queue.isEmpty() && leaves.size() < MAX_LEAVES) {
			BlockPos from = queue.poll();
			int step = steps.get(from);
			if (step >= 7)
				continue;
			for (Direction direction : Direction.values()) {
				BlockPos next = from.offset(direction);
				if (steps.containsKey(next) || !isNaturalLeaf(level.getBlockState(next)))
					continue;
				steps.put(next, step + 1);
				leaves.add(next);
				queue.add(next);
			}
		}
		return leaves;
	}

	private static void dropLeaves(ServerWorld level, Set<BlockPos> leaves) {
		for (BlockPos pos : leaves) {
			if (!level.isBlockLoaded(pos))
				continue;
			BlockState state = level.getBlockState(pos);
			if (isNaturalLeaf(state) && state.hasProperty(LeavesBlock.DISTANCE) && state.get(LeavesBlock.DISTANCE) >= 7) {
				Block.spawnDrops(state, level, pos);
				level.removeBlock(pos, false);
			}
		}
	}

	static boolean isNaturalLeaf(BlockState state) {
		return state.getBlock() instanceof LeavesBlock && state.hasProperty(LeavesBlock.PERSISTENT) && !state.get(LeavesBlock.PERSISTENT);
	}

	private static List<BlockPos> stumps(ServerWorld level, Set<BlockPos> felled) {
		List<BlockPos> stumps = new ArrayList<>();
		for (BlockPos pos : felled) {
			BlockState below = level.getBlockState(pos.down());
			if (felled.contains(pos.up()) && !below.isAir() && !below.isIn(BlockTags.LOGS))
				stumps.add(pos);
		}
		return stumps;
	}

	private static void replant(ServerWorld level, List<BlockPos> stumps, Block sapling) {
		BlockState state = sapling.getDefaultState();
		for (BlockPos pos : stumps) {
			if (!level.isBlockLoaded(pos) || !level.getBlockState(pos).isAir())
				continue;
			restoreNylium(level, pos.down(), sapling);
			if (state.isValidPosition(level, pos))
				level.setBlockState(pos, state);
		}
	}

	private static void restoreNylium(ServerWorld level, BlockPos ground, Block sapling) {
		Block nylium = sapling == Blocks.CRIMSON_FUNGUS ? Blocks.CRIMSON_NYLIUM : sapling == Blocks.WARPED_FUNGUS ? Blocks.WARPED_NYLIUM : null;
		if (nylium != null && level.getBlockState(ground).getBlock() == Blocks.NETHERRACK)
			level.setBlockState(ground, nylium.getDefaultState());
	}

	private static Block sapling(Block log) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(log);
		if (id == null)
			return null;
		String path = id.getPath();
		String sapling = path.endsWith("_stem") ? path.replace("_stem", "_fungus") : path.replace("_log", "_sapling");
		if (sapling.equals(path) || path.startsWith("stripped_"))
			return null;
		ResourceLocation saplingId = new ResourceLocation(id.getNamespace(), sapling);
		return ForgeRegistries.BLOCKS.containsKey(saplingId) ? ForgeRegistries.BLOCKS.getValue(saplingId) : null;
	}
}
