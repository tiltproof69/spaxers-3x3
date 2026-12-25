package com.marvvinekk.spaxers.item;

import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Set;
import java.util.List;
import java.util.HashSet;

import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.area.Radiance;

public class SpaxerItem extends DiggerItem {
	public static final TagKey<Block> MINEABLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath("spaxers", "mineable/spaxer"));
	private static final Set<ItemAbility> ACTIONS = new HashSet<>();

	static {
		ACTIONS.addAll(ItemAbilities.DEFAULT_PICKAXE_ACTIONS);
		ACTIONS.addAll(ItemAbilities.DEFAULT_AXE_ACTIONS);
		ACTIONS.addAll(ItemAbilities.DEFAULT_SHOVEL_ACTIONS);
		ACTIONS.add(ItemAbilities.HOE_DIG);
	}

	public SpaxerItem(SpaxerTier tier) {
		super(tier.tier(), MINEABLE, properties(tier));
	}

	private static Item.Properties properties(SpaxerTier tier) {
		Item.Properties properties = new Item.Properties().attributes(DiggerItem.createAttributes(tier.tier(), tier.attackDamage(), SpaxerTier.ATTACK_SPEED));
		return tier.fireResistant() ? properties.fireResistant() : properties;
	}

	@Override
	public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
		return ACTIONS.contains(ability);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		boolean result = super.mineBlock(stack, level, state, pos, entity);
		SpaxerBreaking.afterMine(level, pos, entity, stack);
		return result;
	}

	@Override
	public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
		return true;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos origin = context.getClickedPos();
		Player player = context.getPlayer();
		boolean axe = player == null || context.getHand() != InteractionHand.MAIN_HAND || !SpaxerArea.shieldFirst(player);
		if (axe && modify(context, origin, ItemAbilities.AXE_STRIP, SoundEvents.AXE_STRIP, -1)) {
			area(context, ItemAbilities.AXE_STRIP, context.getClickedFace());
		} else if (context.getClickedFace() != Direction.DOWN && pathable(context, origin) && modify(context, origin, ItemAbilities.SHOVEL_FLATTEN, SoundEvents.SHOVEL_FLATTEN, -1)) {
			area(context, ItemAbilities.SHOVEL_FLATTEN, Direction.UP);
		} else if ((!axe || (!modify(context, origin, ItemAbilities.AXE_SCRAPE, SoundEvents.AXE_SCRAPE, 3005) && !modify(context, origin, ItemAbilities.AXE_WAX_OFF, SoundEvents.AXE_WAX_OFF, 3004)))
				&& !modify(context, origin, ItemAbilities.SHOVEL_DOUSE, null, 1009)) {
			return InteractionResult.PASS;
		}
		if (player != null)
			context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	private static boolean modify(UseOnContext context, BlockPos pos, ItemAbility ability, SoundEvent sound, int levelEvent) {
		Level level = context.getLevel();
		BlockState modified = level.getBlockState(pos).getToolModifiedState(context, ability, false);
		if (modified == null)
			return false;
		if (sound != null)
			level.playSound(context.getPlayer(), pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (levelEvent >= 0)
			level.levelEvent(context.getPlayer(), levelEvent, pos, 0);
		if (!level.isClientSide()) {
			level.setBlock(pos, modified, 11);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(context.getPlayer(), modified));
		}
		return true;
	}

	public static boolean worksOn(UseOnContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		if (state.is(BlockTags.LOGS) || state.is(Blocks.DIRT_PATH))
			return true;
		for (ItemAbility ability : new ItemAbility[] { ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF, ItemAbilities.SHOVEL_FLATTEN })
			if (state.getToolModifiedState(context, ability, true) != null)
				return true;
		return false;
	}

	private static boolean pathable(UseOnContext context, BlockPos pos) {
		Level level = context.getLevel();
		if (level.getBlockState(pos).getToolModifiedState(context, ItemAbilities.SHOVEL_FLATTEN, true) == null)
			return false;
		Radiance.makeRoom(level, pos.above());
		return level.getBlockState(pos.above()).isAir();
	}

	private static void area(UseOnContext context, ItemAbility ability, Direction face) {
		Level level = context.getLevel();
		if (!SpaxerConfig.AREA.get() || level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown())
			return;
		BlockPos origin = context.getClickedPos();
		for (BlockPos pos : SpaxerArea.plane(origin, face, SpaxerArea.radius(context.getItemInHand()))) {
			if (pos.equals(origin))
				continue;
			UseOnContext at = new UseOnContext(level, player, context.getHand(), context.getItemInHand(), new BlockHitResult(pos.getCenter(), face, pos, false));
			if (ability == ItemAbilities.SHOVEL_FLATTEN && !pathable(at, pos))
				continue;
			if (level.getBlockState(pos).getToolModifiedState(at, ability, true) == null || !AreaUse.allowed(player, level, context.getHand(), pos, face, context.getItemInHand()))
				continue;
			BlockState modified = level.getBlockState(pos).getToolModifiedState(at, ability, false);
			if (modified != null)
				level.setBlock(pos, modified, 11);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		tooltip.add(Component.translatable("tooltip.spaxers.sneak"));
		tooltip.add(Component.translatable("tooltip.spaxers.preview"));
	}
}
