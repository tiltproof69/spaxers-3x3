package com.marvvinekk.spaxers.item;

import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.Tag;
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

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.area.Radiance;

public class SpaxerItem extends DiggerItem {
	public static final Tag.Named<Block> MINEABLE = BlockTags.createOptional(new ResourceLocation("spaxers", "mineable/spaxer"));
	private static final Set<ToolAction> ACTIONS = new HashSet<>();

	static {
		ACTIONS.addAll(ToolActions.DEFAULT_PICKAXE_ACTIONS);
		ACTIONS.addAll(ToolActions.DEFAULT_AXE_ACTIONS);
		ACTIONS.addAll(ToolActions.DEFAULT_SHOVEL_ACTIONS);
		ACTIONS.add(ToolActions.HOE_DIG);
	}

	private final int oldUses;

	public SpaxerItem(SpaxerTier tier) {
		super(tier.attackDamage(), SpaxerTier.ATTACK_SPEED, tier.tier(), MINEABLE, tier.fireResistant() ? new Item.Properties().fireResistant() : new Item.Properties());
		this.oldUses = tier.oldUses();
	}

	@Override
	public int getDamage(ItemStack stack) {
		int damage = super.getDamage(stack);
		int uses = getMaxDamage(stack);
		return damage < uses || oldUses == 0 ? damage : Math.min(uses - 1, (int) ((long) damage * uses / oldUses));
	}

	@Override
	public boolean canPerformAction(ItemStack stack, ToolAction ability) {
		return ACTIONS.contains(ability);
	}

	@Override
	protected boolean allowdedIn(CreativeModeTab tab) {
		return SpaxersTabs.shows(tab);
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
		if (axe && modify(context, origin, ToolActions.AXE_STRIP, SoundEvents.AXE_STRIP, -1)) {
			area(context, ToolActions.AXE_STRIP, context.getClickedFace());
		} else if (context.getClickedFace() != Direction.DOWN && pathable(context, origin) && modify(context, origin, ToolActions.SHOVEL_FLATTEN, SoundEvents.SHOVEL_FLATTEN, -1)) {
			area(context, ToolActions.SHOVEL_FLATTEN, Direction.UP);
		} else if ((!axe || (!modify(context, origin, ToolActions.AXE_SCRAPE, SoundEvents.AXE_SCRAPE, 3005) && !modify(context, origin, ToolActions.AXE_WAX_OFF, SoundEvents.AXE_WAX_OFF, 3004)))
				&& !douse(context, origin)) {
			return InteractionResult.PASS;
		}
		if (player != null)
			context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	private static boolean douse(UseOnContext context, BlockPos pos) {
		Level level = context.getLevel();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof CampfireBlock) || !state.getValue(CampfireBlock.LIT))
			return false;
		BlockState doused = state.setValue(CampfireBlock.LIT, false);
		if (!level.isClientSide()) {
			level.levelEvent(null, 1009, pos, 0);
			level.setBlock(pos, doused, 11);
			level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
		}
		CampfireBlock.dowse(context.getPlayer(), level, pos, state);
		return true;
	}

	private static boolean modify(UseOnContext context, BlockPos pos, ToolAction ability, SoundEvent sound, int levelEvent) {
		Level level = context.getLevel();
		BlockState modified = level.getBlockState(pos).getToolModifiedState(context.getLevel(), pos, context.getPlayer(), context.getItemInHand(), ability);
		if (modified == null)
			return false;
		level.playSound(context.getPlayer(), pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (levelEvent >= 0)
			level.levelEvent(context.getPlayer(), levelEvent, pos, 0);
		if (!level.isClientSide()) {
			level.setBlock(pos, modified, 11);
			level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
		}
		return true;
	}

	public static boolean worksOn(UseOnContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		if (state.is(BlockTags.LOGS) || state.is(Blocks.DIRT_PATH))
			return true;
		for (ToolAction action : new ToolAction[] { ToolActions.AXE_STRIP, ToolActions.AXE_SCRAPE, ToolActions.AXE_WAX_OFF, ToolActions.SHOVEL_FLATTEN })
			if (state.getToolModifiedState(context.getLevel(), context.getClickedPos(), context.getPlayer(), context.getItemInHand(), action) != null)
				return true;
		return false;
	}

	private static boolean pathable(UseOnContext context, BlockPos pos) {
		Level level = context.getLevel();
		if (level.getBlockState(pos).getToolModifiedState(context.getLevel(), pos, context.getPlayer(), context.getItemInHand(), ToolActions.SHOVEL_FLATTEN) == null)
			return false;
		Radiance.makeRoom(level, pos.above());
		return level.getBlockState(pos.above()).isAir();
	}

	private static void area(UseOnContext context, ToolAction ability, Direction face) {
		Level level = context.getLevel();
		if (!SpaxerConfig.AREA.get() || level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown())
			return;
		BlockPos origin = context.getClickedPos();
		for (BlockPos pos : SpaxerArea.plane(origin, face, SpaxerArea.radius(context.getItemInHand()))) {
			if (pos.equals(origin))
				continue;
			UseOnContext at = new UseOnContext(level, player, context.getHand(), context.getItemInHand(), new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
			if (ability == ToolActions.SHOVEL_FLATTEN && !pathable(at, pos))
				continue;
			if (level.getBlockState(pos).getToolModifiedState(at.getLevel(), pos, at.getPlayer(), at.getItemInHand(), ability) == null || !AreaUse.allowed(player, level, context.getHand(), pos, face, context.getItemInHand()))
				continue;
			BlockState modified = level.getBlockState(pos).getToolModifiedState(at.getLevel(), pos, at.getPlayer(), at.getItemInHand(), ability);
			if (modified != null)
				level.setBlock(pos, modified, 11);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(new TranslatableComponent("tooltip.spaxers.sneak"));
		tooltip.add(new TranslatableComponent("tooltip.spaxers.preview"));
	}
}
