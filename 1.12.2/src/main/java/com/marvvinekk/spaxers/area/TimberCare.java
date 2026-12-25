package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.world.WorldEvent;

import net.minecraft.world.WorldServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.init.Blocks;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockNewLog;
import net.minecraft.block.BlockLeaves;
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
	private static final Map<Integer, List<Job>> PENDING = new HashMap<>();

	private static final class Job {
		final long due;
		final Set<BlockPos> leaves;
		final List<BlockPos> stumps;
		final IBlockState sapling;

		Job(long due, Set<BlockPos> leaves, List<BlockPos> stumps, IBlockState sapling) {
			this.due = due;
			this.leaves = leaves;
			this.stumps = stumps;
			this.sapling = sapling;
		}
	}

	private TimberCare() {
	}

	public static void felled(WorldServer level, EntityPlayerMP player, BlockPos origin, Set<BlockPos> logs, IBlockState chopped) {
		boolean leaves = SpaxerConfig.tricks.timberFastLeafDecay, replant = SpaxerConfig.tricks.timberReplant;
		if (logs.isEmpty() || !(leaves || replant))
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.toImmutable());
		int dimension = level.provider.getDimension();
		List<Job> jobs = PENDING.get(dimension);
		if (jobs == null)
			PENDING.put(dimension, jobs = new ArrayList<>());
		jobs.add(new Job(level.getTotalWorldTime() + DELAY, leaves ? treeLeaves(level, felled) : Collections.<BlockPos>emptySet(),
				replant ? stumps(level, felled) : Collections.<BlockPos>emptyList(), replant ? sapling(chopped) : null));
	}

	public static void keepSoil(WorldServer level, Set<BlockPos> area, BlockPos origin, Set<BlockPos> logs) {
		if (logs.isEmpty() || !SpaxerConfig.tricks.timberReplant)
			return;
		Set<BlockPos> felled = new HashSet<>(logs);
		felled.add(origin.toImmutable());
		for (BlockPos stump : stumps(level, felled))
			area.remove(stump.down());
	}

	@SubscribeEvent
	public static void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.world instanceof WorldServer)
			tick((WorldServer) event.world);
	}

	@SubscribeEvent
	public static void onWorldUnload(WorldEvent.Unload event) {
		if (!event.getWorld().isRemote)
			PENDING.remove(event.getWorld().provider.getDimension());
	}

	private static void tick(WorldServer level) {
		List<Job> jobs = PENDING.get(level.provider.getDimension());
		if (jobs == null)
			return;
		for (java.util.Iterator<Job> it = jobs.iterator(); it.hasNext();) {
			Job job = it.next();
			if (level.getTotalWorldTime() < job.due)
				continue;
			dropLeaves(level, job.leaves);
			if (job.sapling != null)
				replant(level, job.stumps, job.sapling);
			it.remove();
		}
		if (jobs.isEmpty())
			PENDING.remove(level.provider.getDimension());
	}

	private static Set<BlockPos> treeLeaves(WorldServer level, Set<BlockPos> felled) {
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
			if (step >= 5)
				continue;
			for (EnumFacing facing : EnumFacing.values()) {
				BlockPos next = from.offset(facing);
				if (steps.containsKey(next) || !isNaturalLeaf(level.getBlockState(next)))
					continue;
				steps.put(next, step + 1);
				leaves.add(next);
				queue.add(next);
			}
		}
		return leaves;
	}

	private static void dropLeaves(WorldServer level, Set<BlockPos> leaves) {
		for (BlockPos pos : leaves) {
			if (!level.isBlockLoaded(pos))
				continue;
			IBlockState state = level.getBlockState(pos);
			if (isNaturalLeaf(state))
				state.getBlock().updateTick(level, pos, state, level.rand);
		}
	}

	private static boolean isNaturalLeaf(IBlockState state) {
		return state.getBlock() instanceof BlockLeaves && state.getPropertyKeys().contains(BlockLeaves.DECAYABLE) && state.getValue(BlockLeaves.DECAYABLE);
	}

	private static List<BlockPos> stumps(WorldServer level, Set<BlockPos> felled) {
		List<BlockPos> stumps = new ArrayList<>();
		for (BlockPos pos : felled) {
			BlockPos below = pos.down();
			IBlockState state = level.getBlockState(below);
			if (felled.contains(pos.up()) && !state.getBlock().isAir(state, level, below) && !state.getBlock().isWood(level, below))
				stumps.add(pos);
		}
		return stumps;
	}

	private static void replant(WorldServer level, List<BlockPos> stumps, IBlockState sapling) {
		for (BlockPos pos : stumps)
			if (level.isBlockLoaded(pos) && level.isAirBlock(pos) && sapling.getBlock().canPlaceBlockAt(level, pos))
				level.setBlockState(pos, sapling);
	}

	private static IBlockState sapling(IBlockState log) {
		BlockPlanks.EnumType type = null;
		if (log.getBlock() == Blocks.LOG)
			type = log.getValue(BlockOldLog.VARIANT);
		else if (log.getBlock() == Blocks.LOG2)
			type = log.getValue(BlockNewLog.VARIANT);
		if (type != null)
			return Blocks.SAPLING.getDefaultState().withProperty(BlockSapling.TYPE, type);
		ResourceLocation id = log.getBlock().getRegistryName();
		if (id == null || !id.getResourcePath().endsWith("_log"))
			return null;
		ResourceLocation saplingId = new ResourceLocation(id.getResourceDomain(), id.getResourcePath().replace("_log", "_sapling"));
		Block sapling = ForgeRegistries.BLOCKS.containsKey(saplingId) ? ForgeRegistries.BLOCKS.getValue(saplingId) : null;
		return sapling == null ? null : sapling.getDefaultState();
	}
}
