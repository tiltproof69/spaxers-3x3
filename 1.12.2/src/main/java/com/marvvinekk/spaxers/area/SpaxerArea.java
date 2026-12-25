package com.marvvinekk.spaxers.area;

import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.common.ForgeHooks;

import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.Block;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.Deque;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxerArea {
	private SpaxerArea() {
	}

	public static boolean isSpaxer(ItemStack stack) {
		return Family.isTool(stack, SpaxersMod.MODID);
	}

	public static int level(ItemStack stack, String enchantment) {
		if (stack == null || stack.isEmpty())
			return 0;
		int best = 0;
		for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
			ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(entry.getKey());
			if (id != null && enchantment.equals(id.getResourcePath()) && Family.isFamily(id.getResourceDomain()))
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

	public static boolean isSpaxerBlock(IBlockState state) {
		String tool = state.getBlock().getHarvestTool(state);
		if ("pickaxe".equals(tool) || "axe".equals(tool) || "shovel".equals(tool))
			return true;
		if (tool != null)
			return false;
		Material m = state.getMaterial();
		return m == Material.ROCK || m == Material.IRON || m == Material.ANVIL || m == Material.WOOD || m == Material.GOURD || m == Material.GROUND || m == Material.GRASS
				|| m == Material.SAND || m == Material.CLAY || m == Material.SNOW || m == Material.CRAFTED_SNOW || m == Material.LEAVES || m == Material.SPONGE;
	}

	public static boolean canStartArea(World world, BlockPos pos, IBlockState state) {
		return isSpaxerBlock(state) && state.getBlockHardness(world, pos) > 0F;
	}

	public static boolean isAreaMineable(World world, BlockPos pos, IBlockState state) {
		return isSpaxerBlock(state) && state.getBlock() != Blocks.FARMLAND && state.getBlockHardness(world, pos) > 0F && !isProtected(state) && !state.getBlock().hasTileEntity(state);
	}

	public static boolean shieldFirst(EntityPlayer player) {
		ItemStack offhand = player.getHeldItemOffhand();
		return offhand.getItem().isShield(offhand, player) && !player.isSneaking();
	}

	public static boolean canSweep(World world, EntityPlayer player, BlockPos pos, IBlockState state) {
		return isAreaMineable(world, pos, state) && ForgeHooks.canHarvestBlock(state.getBlock(), player, world, pos);
	}

	public static boolean isProtected(IBlockState state) {
		ResourceLocation id = state.getBlock().getRegistryName();
		if (id == null)
			return false;
		String key = id.toString();
		for (String[] list : new String[][] { SpaxerConfig.area.blacklist, OwnerConfig.blacklist(OwnerConfig.HAMMERS), OwnerConfig.blacklist(OwnerConfig.DOUBLE_AXES), OwnerConfig.blacklist(OwnerConfig.SPADES) })
			for (String blocked : list)
				if (key.equals(blocked.trim()))
					return true;
		return key.contains("waystone") || key.contains("waypoint");
	}

	public static Vec3d eyes(Entity entity) {
		Vec3d eye = entity.getPositionEyes(1.0F);
		Entity mount = entity.getRidingEntity();
		if (mount == null || entity.posY != mount.posY)
			return eye;
		return eye.addVector(0.0D, mount.getMountedYOffset() + entity.getYOffset(), 0.0D);
	}

	public static EnumFacing targetedFace(Entity entity, World world, BlockPos pos, IBlockState state) {
		EnumFacing clicked = DigSide.of(entity, pos);
		if (clicked != null)
			return clicked;
		Vec3d eye = eyes(entity);
		Vec3d end = eye.add(entity.getLook(1.0F).scale(16.0D));
		RayTraceResult hit = state.collisionRayTrace(world, pos, eye, end);
		if (hit == null)
			hit = Block.FULL_BLOCK_AABB.offset(pos).calculateIntercept(eye, end);
		if (hit != null && hit.sideHit != null)
			return hit.sideHit;
		double dx = eye.x - (pos.getX() + 0.5D), dy = eye.y - (pos.getY() + 0.5D), dz = eye.z - (pos.getZ() + 0.5D);
		double ax = Math.abs(dx), ay = Math.abs(dy), az = Math.abs(dz);
		if (ay >= ax && ay >= az)
			return dy > 0 ? EnumFacing.UP : EnumFacing.DOWN;
		if (ax >= az)
			return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
		return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
	}

	public static List<BlockPos> plane(BlockPos origin, EnumFacing face, int radius) {
		List<BlockPos> positions = new ArrayList<>();
		for (int a = -radius; a <= radius; a++) {
			for (int b = -radius; b <= radius; b++) {
				switch (face.getAxis()) {
					case Y :
						positions.add(origin.add(a, 0, b));
						break;
					case Z :
						positions.add(origin.add(a, b, 0));
						break;
					default :
						positions.add(origin.add(0, a, b));
						break;
				}
			}
		}
		return positions;
	}

	public static List<BlockPos> box(BlockPos origin, EnumFacing face, ItemStack tool) {
		List<BlockPos> positions = new ArrayList<>();
		int radius = radius(tool);
		int depth = depth(tool);
		for (int d = 0; d < depth; d++)
			for (BlockPos pos : plane(origin.offset(face.getOpposite(), d), face, radius))
				if (!pos.equals(origin))
					positions.add(pos);
		return positions;
	}

	public static Set<BlockPos> area(World world, EntityPlayer player, BlockPos origin, IBlockState originState, EnumFacing face, ItemStack tool) {
		Set<BlockPos> result = new LinkedHashSet<>();
		if (SpaxerConfig.area.enabled)
			for (BlockPos pos : box(origin, face, tool))
				if (canSweep(world, player, pos, world.getBlockState(pos)))
					result.add(pos);
		if (SpaxerConfig.tricks.enabled) {
			if (level(tool, "vein_crusher") > 0 && OwnerConfig.on(OwnerConfig.HAMMERS, "veinCrusher.enabled"))
				vein(world, player, origin, originState, result);
			if (level(tool, "timber") > 0 && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "timber.enabled"))
				result.addAll(timberLogs(world, player, origin, originState));
			if (level(tool, "landslide") > 0 && OwnerConfig.on(OwnerConfig.SPADES, "landslide.enabled"))
				landslide(world, player, origin, result);
		}
		return result;
	}

	private static final ThreadLocal<Boolean> BALANCING = ThreadLocal.withInitial(() -> false);

	public static float balancedSpeed(EntityPlayer player, World world, BlockPos pos, IBlockState state, float speed) {
		if (BALANCING.get() || player.isSneaking() || player.isCreative() || player.isSpectator())
			return speed;
		ItemStack tool = player.getHeldItemMainhand();
		if (!isSpaxer(tool) || !canStartArea(world, pos, state))
			return speed;
		BALANCING.set(true);
		try {
			float own = state.getPlayerRelativeBlockHardness(player, world, pos);
			if (own <= 0.0F)
				return speed;
			float slowest = own;
			for (BlockPos p : area(world, player, pos, state, targetedFace(player, world, pos, state), tool))
				slowest = Math.min(slowest, world.getBlockState(p).getPlayerRelativeBlockHardness(player, world, p));
			return slowest < own ? speed * slowest / own : speed;
		} finally {
			BALANCING.set(false);
		}
	}

	public static boolean isOre(IBlockState state) {
		Block block = state.getBlock();
		if (block == Blocks.LIT_REDSTONE_ORE)
			return true;
		Item item = Item.getItemFromBlock(block);
		if (item == Items.AIR)
			return false;
		for (int id : OreDictionary.getOreIDs(new ItemStack(item, 1, block.getMetaFromState(state))))
			if (OreDictionary.getOreName(id).startsWith("ore"))
				return true;
		return false;
	}

	private static void vein(World world, EntityPlayer player, BlockPos origin, IBlockState originState, Set<BlockPos> result) {
		int limit = SpaxerConfig.tricks.veinLimit;
		Set<BlockPos> seen = new HashSet<>(result);
		seen.add(origin);
		Deque<BlockPos> queue = new ArrayDeque<>();
		Deque<Block> kinds = new ArrayDeque<>();
		if (isOre(originState)) {
			queue.add(origin);
			kinds.add(originState.getBlock());
		}
		for (BlockPos pos : result) {
			IBlockState state = world.getBlockState(pos);
			if (isOre(state)) {
				queue.add(pos);
				kinds.add(state.getBlock());
			}
		}
		int added = 0;
		while (!queue.isEmpty() && added < limit) {
			BlockPos from = queue.poll();
			Block kind = kinds.poll();
			for (BlockPos next : BlockPos.getAllInBox(from.add(-1, -1, -1), from.add(1, 1, 1))) {
				if (added >= limit)
					break;
				IBlockState state = world.getBlockState(next);
				if (!sameOre(state.getBlock(), kind) || !seen.add(next.toImmutable()))
					continue;
				if (canSweep(world, player, next, state)) {
					result.add(next.toImmutable());
					queue.add(next.toImmutable());
					kinds.add(kind);
					added++;
				}
			}
		}
	}

	private static boolean sameOre(Block block, Block kind) {
		if (block == kind)
			return true;
		boolean redstone = block == Blocks.REDSTONE_ORE || block == Blocks.LIT_REDSTONE_ORE;
		return redstone && (kind == Blocks.REDSTONE_ORE || kind == Blocks.LIT_REDSTONE_ORE);
	}

	private static final int TIMBER_WALK = 1024;

	public static Set<BlockPos> timberLogs(World world, EntityPlayer player, BlockPos origin, IBlockState originState) {
		if (!originState.getBlock().isWood(world, origin) || !isTreeLog(originState))
			return new HashSet<>();
		Block kind = originState.getBlock();
		int variant = kind.damageDropped(originState);
		int limit = SpaxerConfig.tricks.timberLimit;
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
			for (BlockPos next : BlockPos.getAllInBox(from.add(-1, -1, -1), from.add(1, 1, 1))) {
				if (walked.size() >= TIMBER_WALK)
					break;
				IBlockState state = world.getBlockState(next);
				if (state.getBlock() != kind || kind.damageDropped(state) != variant || !seen.add(next.toImmutable()) || !canSweep(world, player, next, state))
					continue;
				walked.add(next.toImmutable());
				queue.add(next.toImmutable());
				top = Math.max(top, next.getY());
				if (logs.size() < limit)
					logs.add(next.toImmutable());
			}
		}
		Set<BlockPos> canopy = new HashSet<>();
		for (BlockPos log : walked) {
			if (log.getY() < top - 2)
				continue;
			for (BlockPos next : BlockPos.getAllInBox(log.add(-1, -1, -1), log.add(1, 1, 1)))
				if (isNaturalCanopy(world.getBlockState(next)))
					canopy.add(next.toImmutable());
			if (canopy.size() >= 3)
				return logs;
		}
		return new HashSet<>();
	}

	private static boolean isTreeLog(IBlockState state) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
		String path = id == null ? "" : id.getResourcePath();
		return !path.startsWith("stripped_") && !path.endsWith("_wood") && !path.endsWith("_hyphae");
	}

	private static boolean isNaturalCanopy(IBlockState state) {
		return state.getBlock() instanceof BlockLeaves && state.getPropertyKeys().contains(BlockLeaves.DECAYABLE) && state.getValue(BlockLeaves.DECAYABLE);
	}

	private static void landslide(World world, EntityPlayer player, BlockPos origin, Set<BlockPos> result) {
		int limit = SpaxerConfig.tricks.landslideLimit;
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
				IBlockState state = world.getBlockState(up);
				if (!(state.getBlock() instanceof BlockFalling))
					break;
				if (!result.contains(up) && !up.equals(origin)) {
					if (!canSweep(world, player, up, state))
						break;
					result.add(up.toImmutable());
					added++;
				}
				up = up.up();
			}
		}
	}
}
