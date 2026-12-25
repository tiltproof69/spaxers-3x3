package com.marvvinekk.spaxers.area;

import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.ForgeTagHandler;
import net.minecraftforge.common.Tags;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.Tag;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Map;

import java.util.Set;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.Deque;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.marvvinekk.spaxers.item.SpaxerItem;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxerArea {
	public static final Tag.Named<Block> BLACKLIST = ForgeTagHandler.createOptionalTag(ForgeRegistries.BLOCKS, new ResourceLocation(SpaxersMod.MODID, "blacklist"));
	public static final Tag.Named<Block> FAMILY_BLACKLIST = ForgeTagHandler.createOptionalTag(ForgeRegistries.BLOCKS, new ResourceLocation("marvvinekk", "area_blacklist"));

	private SpaxerArea() {
	}

	public static void init() {
	}

	public static boolean isSpaxer(ItemStack stack) {
		if (stack.isEmpty())
			return false;
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
		return SpaxersMod.MODID.equals(id.getNamespace()) && id.getPath().endsWith("_spaxer");
	}

	public static int level(ItemStack stack, String enchantment) {
		if (stack.isEmpty())
			return 0;
		int best = 0;
		for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
			ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(entry.getKey());
			if (id != null && enchantment.equals(id.getPath()) && Family.isFamily(id.getNamespace()))
				best = Math.max(best, entry.getValue());
		}
		return best;
	}

	public static int radius(ItemStack stack) {
		return level(stack, "seismic_shift") > 0 ? 2 : 1;
	}

	public static int depth(ItemStack stack) {
		return 1 + Math.min(2, level(stack, "tunneler"));
	}

	public static boolean isSpaxerBlock(BlockState state) {
		return state.is(SpaxerItem.MINEABLE);
	}

	public static boolean canStartArea(BlockGetter level, BlockPos pos, BlockState state) {
		return isSpaxerBlock(state) && state.getDestroySpeed(level, pos) > 0F;
	}

	public static boolean isAreaMineable(BlockGetter level, BlockPos pos, BlockState state) {
		return isSpaxerBlock(state) && !state.is(Blocks.FARMLAND) && state.getDestroySpeed(level, pos) > 0F && !isProtected(state) && level.getBlockEntity(pos) == null;
	}

	public static boolean shieldFirst(Player player) {
		return player.getOffhandItem().canPerformAction(ToolActions.SHIELD_BLOCK) && !player.isSecondaryUseActive();
	}

	public static boolean canSweep(BlockGetter level, Player player, BlockPos pos, BlockState state) {
		return isAreaMineable(level, pos, state) && player.hasCorrectToolForDrops(state);
	}

	public static boolean isProtected(BlockState state) {
		if (state.is(BLACKLIST) || state.is(FAMILY_BLACKLIST))
			return true;
		String key = ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
		return key.contains("waystone") || key.contains("waypoint");
	}

	public static Vec3 eyes(Entity entity) {
		Vec3 eye = entity.getEyePosition(1.0F);
		Entity mount = entity.getVehicle();
		if (mount == null || entity.getY() != mount.getY())
			return eye;
		return eye.add(0.0D, mount.getPassengersRidingOffset() + entity.getMyRidingOffset(), 0.0D);
	}

	public static Direction targetedFace(Entity entity, BlockGetter level, BlockPos pos, BlockState state) {
		Direction clicked = DigSide.of(entity, pos);
		if (clicked != null)
			return clicked;
		Vec3 eye = eyes(entity);
		Vec3 end = eye.add(entity.getViewVector(1.0F).scale(16.0D));
		VoxelShape shape = state.getShape(level, pos, CollisionContext.of(entity));
		BlockHitResult hit = shape.isEmpty() ? null : shape.clip(eye, end, pos);
		if (hit == null)
			hit = Shapes.block().clip(eye, end, pos);
		if (hit != null)
			return hit.getDirection();
		Vec3 d = eye.subtract(Vec3.atCenterOf(pos));
		double ax = Math.abs(d.x), ay = Math.abs(d.y), az = Math.abs(d.z);
		if (ay >= ax && ay >= az)
			return d.y > 0 ? Direction.UP : Direction.DOWN;
		if (ax >= az)
			return d.x > 0 ? Direction.EAST : Direction.WEST;
		return d.z > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	public static List<BlockPos> plane(BlockPos origin, Direction face, int radius) {
		List<BlockPos> positions = new ArrayList<>();
		for (int a = -radius; a <= radius; a++) {
			for (int b = -radius; b <= radius; b++) {
				positions.add(switch (face.getAxis()) {
					case Y -> origin.offset(a, 0, b);
					case Z -> origin.offset(a, b, 0);
					case X -> origin.offset(0, a, b);
				});
			}
		}
		return positions;
	}

	public static List<BlockPos> box(BlockPos origin, Direction face, ItemStack tool) {
		List<BlockPos> positions = new ArrayList<>();
		int radius = radius(tool);
		int depth = depth(tool);
		for (int d = 0; d < depth; d++)
			for (BlockPos pos : plane(origin.relative(face.getOpposite(), d), face, radius))
				if (!pos.equals(origin))
					positions.add(pos);
		return positions;
	}

	public static Set<BlockPos> area(BlockGetter level, Player player, BlockPos origin, BlockState originState, Direction face, ItemStack tool) {
		Set<BlockPos> result = new LinkedHashSet<>();
		if (SpaxerConfig.AREA.get())
			for (BlockPos pos : box(origin, face, tool))
				if (canSweep(level, player, pos, level.getBlockState(pos)))
					result.add(pos);
		if (SpaxerConfig.TRICKS.get()) {
			if (level(tool, "vein_crusher") > 0 && OwnerConfig.on(OwnerConfig.HAMMERS, "VEIN_CRUSHER"))
				vein(level, player, origin, originState, result);
			if (level(tool, "timber") > 0 && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "TIMBER"))
				result.addAll(timberLogs(level, player, origin, originState));
			if (level(tool, "landslide") > 0 && OwnerConfig.on(OwnerConfig.SPADES, "LANDSLIDE"))
				landslide(level, player, origin, result);
		}
		return result;
	}

	private static final ThreadLocal<Boolean> BALANCING = ThreadLocal.withInitial(() -> false);

	public static float balancedSpeed(Player player, BlockGetter level, BlockPos pos, BlockState state, float speed) {
		if (BALANCING.get() || player.isShiftKeyDown() || player.isCreative() || player.isSpectator())
			return speed;
		ItemStack tool = player.getMainHandItem();
		if (!isSpaxer(tool) || !canStartArea(level, pos, state))
			return speed;
		BALANCING.set(true);
		try {
			float own = state.getDestroyProgress(player, level, pos);
			if (own <= 0.0F)
				return speed;
			float slowest = own;
			for (BlockPos p : area(level, player, pos, state, targetedFace(player, level, pos, state), tool))
				slowest = Math.min(slowest, level.getBlockState(p).getDestroyProgress(player, level, p));
			return slowest < own ? speed * slowest / own : speed;
		} finally {
			BALANCING.set(false);
		}
	}

	private static boolean isOre(BlockState state) {
		if (state.is(Tags.Blocks.ORES))
			return true;
		String path = ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
		return path.startsWith("deepslate_") && path.endsWith("_ore");
	}

	private static boolean sameOre(BlockState state, Block kind) {
		if (state.is(kind))
			return true;
		if (!isOre(state))
			return false;
		ResourceLocation a = ForgeRegistries.BLOCKS.getKey(state.getBlock()), b = ForgeRegistries.BLOCKS.getKey(kind);
		return a.getNamespace().equals(b.getNamespace()) && (a.getPath().equals("deepslate_" + b.getPath()) || b.getPath().equals("deepslate_" + a.getPath()));
	}

	private static void vein(BlockGetter level, Player player, BlockPos origin, BlockState originState, Set<BlockPos> result) {
		int limit = SpaxerConfig.VEIN_LIMIT.get();
		Set<BlockPos> seen = new HashSet<>(result);
		seen.add(origin);
		Deque<BlockPos> queue = new ArrayDeque<>();
		Deque<Block> kinds = new ArrayDeque<>();
		if (isOre(originState)) {
			queue.add(origin);
			kinds.add(originState.getBlock());
		}
		for (BlockPos pos : result) {
			BlockState state = level.getBlockState(pos);
			if (isOre(state)) {
				queue.add(pos);
				kinds.add(state.getBlock());
			}
		}
		int added = 0;
		while (!queue.isEmpty() && added < limit) {
			BlockPos from = queue.poll();
			Block kind = kinds.poll();
			for (BlockPos next : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
				if (added >= limit)
					break;
				BlockState state = level.getBlockState(next);
				if (!sameOre(state, kind) || !seen.add(next.immutable()))
					continue;
				if (canSweep(level, player, next, state)) {
					result.add(next.immutable());
					queue.add(next.immutable());
					kinds.add(kind);
					added++;
				}
			}
		}
	}

	private static final int TIMBER_WALK = 1024;
	private static final int TIMBER_CANOPY = 3;
	private static final int TIMBER_WART = 6;

	public static Set<BlockPos> timberLogs(BlockGetter level, Player player, BlockPos origin, BlockState originState) {
		if (!originState.is(BlockTags.LOGS) || !isTreeLog(originState))
			return new HashSet<>();
		Block kind = originState.getBlock();
		int limit = SpaxerConfig.TIMBER_LIMIT.get();
		Set<BlockPos> logs = new LinkedHashSet<>();
		List<BlockPos> walked = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		walked.add(origin);
		int top = origin.getY();
		while (!queue.isEmpty() && walked.size() < TIMBER_WALK) {
			BlockPos from = queue.poll();
			for (BlockPos next : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
				if (walked.size() >= TIMBER_WALK)
					break;
				BlockState state = level.getBlockState(next);
				if (!state.is(kind) || !seen.add(next.immutable()) || !canSweep(level, player, next, state))
					continue;
				walked.add(next.immutable());
				queue.add(next.immutable());
				top = Math.max(top, next.getY());
				if (logs.size() < limit)
					logs.add(next.immutable());
			}
		}
		return hasCanopy(level, walked, top, ForgeRegistries.BLOCKS.getKey(kind).getPath().endsWith("_stem")) ? logs : new HashSet<>();
	}

	private static boolean hasCanopy(BlockGetter level, List<BlockPos> logs, int top, boolean fungus) {
		Set<BlockPos> leaves = new HashSet<>(), warts = new HashSet<>();
		for (BlockPos log : logs) {
			if (log.getY() < top - 2)
				continue;
			for (BlockPos next : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
				BlockState state = level.getBlockState(next);
				if (TimberCare.isNaturalLeaf(state) && leaves.add(next.immutable()) && leaves.size() >= TIMBER_CANOPY)
					return true;
				if (fungus && state.is(BlockTags.WART_BLOCKS) && warts.add(next.immutable()) && warts.size() >= TIMBER_WART)
					return true;
			}
		}
		return false;
	}

	private static boolean isTreeLog(BlockState state) {
		String path = ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
		return !path.startsWith("stripped_") && !path.endsWith("_wood") && !path.endsWith("_hyphae");
	}

	private static void landslide(BlockGetter level, Player player, BlockPos origin, Set<BlockPos> result) {
		int limit = SpaxerConfig.LANDSLIDE_LIMIT.get();
		List<BlockPos> columns = new ArrayList<>(result);
		columns.add(origin);
		columns.sort(Comparator.comparingInt(pos -> {
			int dx = pos.getX() - origin.getX(), dz = pos.getZ() - origin.getZ();
			return dx * dx + dz * dz;
		}));
		int added = 0;
		for (BlockPos base : columns) {
			BlockPos up = base.above();
			while (added < limit) {
				BlockState state = level.getBlockState(up);
				if (!(state.getBlock() instanceof FallingBlock))
					break;
				if (!result.contains(up) && !up.equals(origin)) {
					if (!canSweep(level, player, up, state))
						break;
					result.add(up.immutable());
					added++;
				}
				up = up.above();
			}
		}
	}
}
