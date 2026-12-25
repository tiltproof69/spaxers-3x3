package com.marvvinekk.spaxers.area;

import net.minecraftforge.common.ForgeTagHandler;
import net.minecraftforge.common.Tags;

import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockReader;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.tags.ITag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.ToolType;
import net.minecraft.block.material.Material;

import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;

import java.util.stream.Stream;
import java.util.stream.Collectors;
import java.util.Map;

import java.util.Set;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.Deque;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxerArea {
	public static final ITag<Block> BLACKLIST = ForgeTagHandler.createOptionalTag(ForgeRegistries.BLOCKS, new ResourceLocation(SpaxersMod.MODID, "blacklist"));
	public static final ITag<Block> FAMILY_BLACKLIST = ForgeTagHandler.createOptionalTag(ForgeRegistries.BLOCKS, new ResourceLocation("marvvinekk", "area_blacklist"));
	private static final List<ITag<Block>> TOOL_BLACKLISTS = Stream.of("hammers", "double_axes", "spades").<ITag<Block>>map(mod -> ForgeTagHandler.createOptionalTag(ForgeRegistries.BLOCKS, new ResourceLocation(mod, "blacklist"))).collect(Collectors.toList());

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
		ToolType tool = state.getHarvestTool();
		if (tool == ToolType.PICKAXE || tool == ToolType.AXE || tool == ToolType.SHOVEL || tool == ToolType.HOE)
			return true;
		if (tool != null)
			return false;
		Material m = state.getMaterial();
		return m == Material.ROCK || m == Material.IRON || m == Material.ANVIL || m == Material.WOOD || m == Material.NETHER_WOOD || m == Material.BAMBOO || m == Material.GOURD
				|| m == Material.EARTH || m == Material.ORGANIC || m == Material.SAND || m == Material.CLAY || m == Material.SNOW || m == Material.SNOW_BLOCK || m == Material.LEAVES
				|| m == Material.SPONGE;
	}

	public static boolean canStartArea(IBlockReader level, BlockPos pos, BlockState state) {
		return isSpaxerBlock(state) && state.getBlockHardness(level, pos) > 0F;
	}

	public static boolean isAreaMineable(IBlockReader level, BlockPos pos, BlockState state) {
		return isSpaxerBlock(state) && !state.isIn(Blocks.FARMLAND) && state.getBlockHardness(level, pos) > 0F && !isProtected(state) && level.getTileEntity(pos) == null;
	}

	public static boolean shieldFirst(PlayerEntity player) {
		return player.getHeldItemOffhand().isShield(player) && !player.isSecondaryUseActive();
	}

	public static boolean canSweep(IBlockReader level, PlayerEntity player, BlockPos pos, BlockState state) {
		return isAreaMineable(level, pos, state) && player.func_234569_d_(state);
	}

	public static boolean isProtected(BlockState state) {
		if (state.isIn(BLACKLIST) || state.isIn(FAMILY_BLACKLIST) || TOOL_BLACKLISTS.stream().anyMatch(state::isIn))
			return true;
		String key = ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
		return key.contains("waystone") || key.contains("waypoint");
	}

	public static Vector3d eyes(Entity entity) {
		Vector3d eye = entity.getEyePosition(1.0F);
		Entity mount = entity.getRidingEntity();
		if (mount == null || entity.getPosY() != mount.getPosY())
			return eye;
		return eye.add(0.0D, mount.getMountedYOffset() + entity.getYOffset(), 0.0D);
	}

	public static Direction targetedFace(Entity entity, IBlockReader level, BlockPos pos, BlockState state) {
		Direction clicked = DigSide.of(entity, pos);
		if (clicked != null)
			return clicked;
		Vector3d eye = eyes(entity);
		Vector3d end = eye.add(entity.getLook(1.0F).scale(16.0D));
		VoxelShape shape = state.getShape(level, pos, ISelectionContext.forEntity(entity));
		BlockRayTraceResult hit = shape.isEmpty() ? null : shape.rayTrace(eye, end, pos);
		if (hit == null)
			hit = VoxelShapes.fullCube().rayTrace(eye, end, pos);
		if (hit != null)
			return hit.getFace();
		Vector3d d = eye.subtract(Vector3d.copyCentered(pos));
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
				Direction.Axis axis = face.getAxis();
				positions.add(axis == Direction.Axis.Y ? origin.add(a, 0, b) : axis == Direction.Axis.Z ? origin.add(a, b, 0) : origin.add(0, a, b));
			}
		}
		return positions;
	}

	public static List<BlockPos> box(BlockPos origin, Direction face, ItemStack tool) {
		List<BlockPos> positions = new ArrayList<>();
		int radius = radius(tool);
		int depth = depth(tool);
		for (int d = 0; d < depth; d++)
			for (BlockPos pos : plane(origin.offset(face.getOpposite(), d), face, radius))
				if (!pos.equals(origin))
					positions.add(pos);
		return positions;
	}

	public static Set<BlockPos> area(IBlockReader level, PlayerEntity player, BlockPos origin, BlockState originState, Direction face, ItemStack tool) {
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

	public static float balancedSpeed(PlayerEntity player, IBlockReader level, BlockPos pos, BlockState state, float speed) {
		if (BALANCING.get() || player.isSneaking() || player.isCreative() || player.isSpectator())
			return speed;
		ItemStack tool = player.getHeldItemMainhand();
		if (!isSpaxer(tool) || !canStartArea(level, pos, state))
			return speed;
		BALANCING.set(true);
		try {
			float own = state.getPlayerRelativeBlockHardness(player, level, pos);
			if (own <= 0.0F)
				return speed;
			float slowest = own;
			for (BlockPos p : area(level, player, pos, state, targetedFace(player, level, pos, state), tool))
				slowest = Math.min(slowest, level.getBlockState(p).getPlayerRelativeBlockHardness(player, level, p));
			return slowest < own ? speed * slowest / own : speed;
		} finally {
			BALANCING.set(false);
		}
	}

	private static void vein(IBlockReader level, PlayerEntity player, BlockPos origin, BlockState originState, Set<BlockPos> result) {
		int limit = SpaxerConfig.VEIN_LIMIT.get();
		Set<BlockPos> seen = new HashSet<>(result);
		seen.add(origin);
		Deque<BlockPos> queue = new ArrayDeque<>();
		Deque<Block> kinds = new ArrayDeque<>();
		if (originState.isIn(Tags.Blocks.ORES)) {
			queue.add(origin);
			kinds.add(originState.getBlock());
		}
		for (BlockPos pos : result) {
			BlockState state = level.getBlockState(pos);
			if (state.isIn(Tags.Blocks.ORES)) {
				queue.add(pos);
				kinds.add(state.getBlock());
			}
		}
		int added = 0;
		while (!queue.isEmpty() && added < limit) {
			BlockPos from = queue.poll();
			Block kind = kinds.poll();
			for (BlockPos next : BlockPos.getAllInBoxMutable(from.add(-1, -1, -1), from.add(1, 1, 1))) {
				if (added >= limit)
					break;
				BlockState state = level.getBlockState(next);
				if (!state.isIn(kind) || !seen.add(next.toImmutable()))
					continue;
				if (canSweep(level, player, next, state)) {
					result.add(next.toImmutable());
					queue.add(next.toImmutable());
					kinds.add(kind);
					added++;
				}
			}
		}
	}

	private static final int TIMBER_WALK = 1024;
	private static final int TIMBER_CANOPY = 3;
	private static final int TIMBER_WART = 6;

	public static Set<BlockPos> timberLogs(IBlockReader level, PlayerEntity player, BlockPos origin, BlockState originState) {
		if (!originState.isIn(BlockTags.LOGS) || !isTreeLog(originState))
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
			for (BlockPos next : BlockPos.getAllInBoxMutable(from.add(-1, -1, -1), from.add(1, 1, 1))) {
				if (walked.size() >= TIMBER_WALK)
					break;
				BlockState state = level.getBlockState(next);
				if (!state.isIn(kind) || !seen.add(next.toImmutable()) || !canSweep(level, player, next, state))
					continue;
				walked.add(next.toImmutable());
				queue.add(next.toImmutable());
				top = Math.max(top, next.getY());
				if (logs.size() < limit)
					logs.add(next.toImmutable());
			}
		}
		return hasCanopy(level, walked, top, ForgeRegistries.BLOCKS.getKey(kind).getPath().endsWith("_stem")) ? logs : new HashSet<>();
	}

	private static boolean hasCanopy(IBlockReader level, List<BlockPos> logs, int top, boolean fungus) {
		Set<BlockPos> leaves = new HashSet<>(), warts = new HashSet<>();
		for (BlockPos log : logs) {
			if (log.getY() < top - 2)
				continue;
			for (BlockPos next : BlockPos.getAllInBoxMutable(log.add(-1, -1, -1), log.add(1, 1, 1))) {
				BlockState state = level.getBlockState(next);
				if (TimberCare.isNaturalLeaf(state) && leaves.add(next.toImmutable()) && leaves.size() >= TIMBER_CANOPY)
					return true;
				if (fungus && state.isIn(BlockTags.WART_BLOCKS) && warts.add(next.toImmutable()) && warts.size() >= TIMBER_WART)
					return true;
			}
		}
		return false;
	}

	private static boolean isTreeLog(BlockState state) {
		String path = ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
		return !path.startsWith("stripped_") && !path.endsWith("_wood") && !path.endsWith("_hyphae");
	}

	private static void landslide(IBlockReader level, PlayerEntity player, BlockPos origin, Set<BlockPos> result) {
		int limit = SpaxerConfig.LANDSLIDE_LIMIT.get();
		List<BlockPos> columns = new ArrayList<>(result);
		columns.add(origin);
		columns.sort(Comparator.comparingInt(pos -> {
			int dx = pos.getX() - origin.getX(), dz = pos.getZ() - origin.getZ();
			return dx * dx + dz * dz;
		}));
		int added = 0;
		for (BlockPos base : columns) {
			BlockPos up = base.up();
			while (added < limit) {
				BlockState state = level.getBlockState(up);
				if (!(state.getBlock() instanceof FallingBlock))
					break;
				if (!result.contains(up) && !up.equals(origin)) {
					if (!canSweep(level, player, up, state))
						break;
					result.add(up.toImmutable());
					added++;
				}
				up = up.up();
			}
		}
	}
}
