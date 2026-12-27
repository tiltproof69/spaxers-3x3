package com.marvvinekk.spaxers.item;

import net.minecraft.world.item.CreativeModeTab;
import com.marvvinekk.spaxers.init.SpaxersTabs;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.List;

import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.area.Radiance;

public class SpaxerItem extends DiggerItem {
	public static final TagKey<Block> MINEABLE = TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation("spaxers", "mineable/spaxer"));

	public SpaxerItem(SpaxerTier tier) {
		super(tier.attackDamage(), SpaxerTier.ATTACK_SPEED, tier.tier(), MINEABLE, tier.fireResistant() ? new Item.Properties().fireResistant() : new Item.Properties());
	}

	@Override
	protected boolean allowedIn(CreativeModeTab tab) {
		return SpaxersTabs.shows(tab);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		boolean result = super.mineBlock(stack, level, state, pos, entity);
		SpaxerBreaking.afterMine(level, pos, entity, stack);
		return result;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos origin = context.getClickedPos();
		BlockState state = level.getBlockState(origin);
		boolean axe = context.getPlayer() == null || context.getHand() != InteractionHand.MAIN_HAND || !SpaxerArea.shieldFirst(context.getPlayer());
		boolean strip = axe && Axe.stripped(state) != null;
		if (!strip && context.getClickedFace() != Direction.DOWN && Shovel.path(state) != null)
			Radiance.makeRoom(level, origin.above());
		boolean flatten = !strip && context.getClickedFace() != Direction.DOWN && level.getBlockState(origin.above()).isAir() && Shovel.path(state) != null;
		InteractionResult result = axe ? Items.IRON_AXE.useOn(context) : InteractionResult.PASS;
		if (!result.consumesAction())
			result = Items.IRON_SHOVEL.useOn(context);
		if (result.consumesAction() && (strip || flatten))
			area(context, strip);
		return result;
	}

	public static boolean worksOn(UseOnContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		return state.is(BlockTags.LOGS) || state.is(Blocks.DIRT_PATH) || Axe.stripped(state) != null || WeatheringCopper.getPrevious(state).isPresent()
				|| HoneycombItem.WAX_OFF_BY_BLOCK.get().containsKey(state.getBlock()) || Shovel.path(state) != null;
	}

	private static void area(UseOnContext context, boolean strip) {
		Level level = context.getLevel();
		if (!SpaxerConfig.AREA.get() || level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown())
			return;
		BlockPos origin = context.getClickedPos();
		Direction face = strip ? context.getClickedFace() : Direction.UP;
		for (BlockPos pos : SpaxerArea.plane(origin, face, SpaxerArea.radius(context.getItemInHand()))) {
			if (pos.equals(origin))
				continue;
			BlockState state = level.getBlockState(pos);
			if (!strip && Shovel.path(state) != null)
				Radiance.makeRoom(level, pos.above());
			BlockState modified = strip ? Axe.stripped(state) : level.getBlockState(pos.above()).isAir() ? Shovel.path(state) : null;
			if (modified != null && AreaUse.allowed(player, level, context.getHand(), pos, face, context.getItemInHand()))
				level.setBlock(pos, modified, 11);
		}
	}

	private static final class Axe extends AxeItem {
		private Axe() {
			super(null, 0.0F, 0.0F, null);
		}

	static BlockState stripped(BlockState state) {
			Block block = STRIPPABLES.get(state.getBlock());
			return block == null ? null : block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
		}
	}

	private static final class Shovel extends ShovelItem {
		private Shovel() {
			super(null, 0.0F, 0.0F, null);
		}

		static BlockState path(BlockState state) {
			return FLATTENABLES.get(state.getBlock());
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(Component.translatable("tooltip.spaxers.sneak"));
		tooltip.add(Component.translatable("tooltip.spaxers.preview"));
	}
}
