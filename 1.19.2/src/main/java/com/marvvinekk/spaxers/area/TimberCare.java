package com.marvvinekk.spaxers.area;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Deque;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID)
public final class TimberCare {
	private static final int DELAY = 20;
	private static final int MAX_LEAVES = 2048;
	private static final int ROOTS = 8;
	private static final Map<ResourceKey<Level>, List<Job>> PENDING = new HashMap<>();

	private record Job(long due, Set<BlockPos> leaves, List<BlockPos> stumps, Block sapling) {
	}

	private TimberCare() {
	}

	public static void felled(ServerLevel level, ServerPlayer player, BlockPos origin, Set<BlockPos> logs, BlockState chopped) {
		boolean leaves = SpaxerConfig.TIMBER_FAST_LEAVES.get(), replant = SpaxerConfig.TIMBER_REPLANT.get();
		if (logs.isEmpty() || !(leaves || replant))
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.immutable());
		PENDING.computeIfAbsent(level.dimension(), k -> new ArrayList<>()).add(new Job(level.getGameTime() + DELAY, leaves ? treeLeaves(level, felled) : Set.of(),
				replant ? stumps(level, felled) : List.of(), replant ? sapling(level, felled, chopped.getBlock()) : null));
	}

	public static void keepSoil(ServerLevel level, Set<BlockPos> area, BlockPos origin, Set<BlockPos> logs) {
		if (logs.isEmpty() || !SpaxerConfig.TIMBER_REPLANT.get())
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.immutable());
		for (BlockPos stump : stumps(level, felled))
			area.remove(stump.below());
	}

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level)
			tick(level);
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		PENDING.clear();
	}

	private static void tick(ServerLevel level) {
		List<Job> jobs = PENDING.get(level.dimension());
		if (jobs == null)
			return;
		jobs.removeIf(job -> {
			if (level.getGameTime() < job.due())
				return false;
			dropLeaves(level, job.leaves());
			if (job.sapling() != null)
				replant(level, job.stumps(), job.sapling());
			return true;
		});
		if (jobs.isEmpty())
			PENDING.remove(level.dimension());
	}

	private static Set<BlockPos> treeLeaves(ServerLevel level, Set<BlockPos> felled) {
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
				BlockPos next = from.relative(direction);
				if (steps.containsKey(next) || !isNaturalLeaf(level.getBlockState(next)))
					continue;
				steps.put(next, step + 1);
				leaves.add(next);
				queue.add(next);
			}
		}
		return leaves;
	}

	private static void dropLeaves(ServerLevel level, Set<BlockPos> leaves) {
		for (BlockPos pos : leaves) {
			if (!level.isLoaded(pos))
				continue;
			BlockState state = level.getBlockState(pos);
			if (isNaturalLeaf(state) && state.hasProperty(LeavesBlock.DISTANCE) && state.getValue(LeavesBlock.DISTANCE) >= 7) {
				Block.dropResources(state, level, pos);
				level.removeBlock(pos, false);
			}
		}
	}

	static boolean isNaturalLeaf(BlockState state) {
		return state.getBlock() instanceof LeavesBlock && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
	}

	private static List<BlockPos> stumps(ServerLevel level, Set<BlockPos> felled) {
		List<BlockPos> stumps = new ArrayList<>();
		for (BlockPos pos : felled) {
			BlockState below = level.getBlockState(pos.below());
			if (felled.contains(pos.above()) && !below.isAir() && !below.is(BlockTags.LOGS))
				stumps.add(below.is(Blocks.MANGROVE_ROOTS) ? underRoots(level, pos) : pos);
		}
		return stumps;
	}

	private static BlockPos underRoots(ServerLevel level, BlockPos stump) {
		BlockPos pos = stump.below();
		while (stump.getY() - pos.getY() < ROOTS && isRootSpace(level.getBlockState(pos.below())))
			pos = pos.below();
		return pos;
	}

	private static boolean isRootSpace(BlockState state) {
		return state.isAir() || state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.WATER);
	}

	private static void replant(ServerLevel level, List<BlockPos> stumps, Block sapling) {
		for (BlockPos pos : stumps) {
			if (!level.isLoaded(pos))
				continue;
			BlockState state = sapling.defaultBlockState(), there = level.getBlockState(pos);
			boolean propagule = state.hasProperty(BlockStateProperties.WATERLOGGED);
			if (!there.isAir() && !(propagule && isRootSpace(there)))
				continue;
			if (propagule)
				state = state.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
			restoreNylium(level, pos.below(), sapling);
			if (state.canSurvive(level, pos))
				level.setBlockAndUpdate(pos, state);
		}
	}

	private static void restoreNylium(ServerLevel level, BlockPos ground, Block sapling) {
		Block nylium = sapling == Blocks.CRIMSON_FUNGUS ? Blocks.CRIMSON_NYLIUM : sapling == Blocks.WARPED_FUNGUS ? Blocks.WARPED_NYLIUM : null;
		if (nylium != null && level.getBlockState(ground).is(Blocks.NETHERRACK))
			level.setBlockAndUpdate(ground, nylium.defaultBlockState());
	}

	private static Block sapling(ServerLevel level, Set<BlockPos> felled, Block log) {
		Map<Block, Integer> leaves = new HashMap<>();
		Set<BlockPos> seen = new HashSet<>();
		for (BlockPos pos : felled)
			for (Direction direction : Direction.values()) {
				BlockPos next = pos.relative(direction);
				BlockState state = level.getBlockState(next);
				if (isNaturalLeaf(state) && seen.add(next))
					leaves.merge(state.getBlock(), 1, Integer::sum);
			}
		Block most = null;
		for (Map.Entry<Block, Integer> entry : leaves.entrySet())
			if (most == null || entry.getValue() > leaves.get(most))
				most = entry.getKey();
		if (most == Blocks.AZALEA_LEAVES)
			return Blocks.AZALEA;
		if (most == Blocks.FLOWERING_AZALEA_LEAVES)
			return Blocks.FLOWERING_AZALEA;
		return sapling(log);
	}

	private static Block sapling(Block log) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(log);
		String path = id.getPath();
		String sapling = path.equals("mangrove_log") ? "mangrove_propagule" : path.endsWith("_stem") ? path.replace("_stem", "_fungus") : path.replace("_log", "_sapling");
		if (sapling.equals(path) || path.startsWith("stripped_"))
			return null;
		ResourceLocation saplingId = new ResourceLocation(id.getNamespace(), sapling);
		return ForgeRegistries.BLOCKS.containsKey(saplingId) ? ForgeRegistries.BLOCKS.getValue(saplingId) : null;
	}
}
