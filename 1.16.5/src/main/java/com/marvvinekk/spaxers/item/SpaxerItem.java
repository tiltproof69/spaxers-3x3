package com.marvvinekk.spaxers.item;

import net.minecraftforge.common.ToolType;

import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.world.World;
import net.minecraft.item.ItemUseContext;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ToolItem;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tags.BlockTags;

import java.util.List;
import java.util.Collections;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.area.Radiance;

public class SpaxerItem extends ToolItem {
	private final int oldUses;

	public SpaxerItem(SpaxerTier tier) {
		super(tier.attackDamage(), SpaxerTier.ATTACK_SPEED, tier.tier(), Collections.emptySet(), tools(tier, tier.fireResistant() ? new Item.Properties().isImmuneToFire() : new Item.Properties()));
		this.oldUses = tier.oldUses();
	}

	@Override
	public int getDamage(ItemStack stack) {
		int damage = super.getDamage(stack);
		int uses = getMaxDamage(stack);
		return damage < uses || oldUses == 0 ? damage : Math.min(uses - 1, (int) ((long) damage * uses / oldUses));
	}

	private static Item.Properties tools(SpaxerTier tier, Item.Properties properties) {
		int level = tier.tier().getHarvestLevel();
		return properties.addToolType(ToolType.PICKAXE, level).addToolType(ToolType.AXE, level).addToolType(ToolType.SHOVEL, level).addToolType(ToolType.HOE, level);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return SpaxerArea.isSpaxerBlock(state) ? this.efficiency : super.getDestroySpeed(stack, state);
	}

	@Override
	public boolean canHarvestBlock(BlockState state) {
		if (state.getHarvestTool() == ToolType.PICKAXE)
			return getTier().getHarvestLevel() >= state.getHarvestLevel();
		Material material = state.getMaterial();
		return material == Material.ROCK || material == Material.IRON || material == Material.ANVIL || state.isIn(Blocks.SNOW) || state.isIn(Blocks.SNOW_BLOCK);
	}

	@Override
	protected boolean isInGroup(ItemGroup tab) {
		return SpaxersTabs.shows(tab);
	}

	@Override
	public boolean onBlockDestroyed(ItemStack stack, World level, BlockState state, BlockPos pos, LivingEntity entity) {
		boolean result = super.onBlockDestroyed(stack, level, state, pos, entity);
		SpaxerBreaking.afterMine(level, pos, entity, stack);
		return result;
	}

	@Override
	public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
		return true;
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext context) {
		World level = context.getWorld();
		BlockPos origin = context.getPos();
		PlayerEntity player = context.getPlayer();
		boolean axe = player == null || context.getHand() != Hand.MAIN_HAND || !SpaxerArea.shieldFirst(player);
		if (axe && modify(context, origin, ToolType.AXE, SoundEvents.ITEM_AXE_STRIP)) {
			area(context, ToolType.AXE, context.getFace());
		} else if (context.getFace() != Direction.DOWN && pathable(context, origin) && modify(context, origin, ToolType.SHOVEL, SoundEvents.ITEM_SHOVEL_FLATTEN)) {
			area(context, ToolType.SHOVEL, Direction.UP);
		} else if (!douse(context, origin)) {
			return ActionResultType.PASS;
		}
		if (player != null && !level.isRemote())
			context.getItem().damageItem(1, player, p -> p.sendBreakAnimation(context.getHand()));
		return ActionResultType.func_233537_a_(level.isRemote());
	}

	private static boolean douse(ItemUseContext context, BlockPos pos) {
		World level = context.getWorld();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof CampfireBlock) || !state.get(CampfireBlock.LIT))
			return false;
		if (!level.isRemote()) {
			level.playEvent(null, 1009, pos, 0);
			level.setBlockState(pos, state.with(CampfireBlock.LIT, false), 11);
		}
		CampfireBlock.extinguish(level, pos, state);
		return true;
	}

	private static boolean modify(ItemUseContext context, BlockPos pos, ToolType tool, SoundEvent sound) {
		World level = context.getWorld();
		BlockState modified = level.getBlockState(pos).getToolModifiedState(level, pos, context.getPlayer(), context.getItem(), tool);
		if (modified == null)
			return false;
		level.playSound(context.getPlayer(), pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
		if (!level.isRemote())
			level.setBlockState(pos, modified, 11);
		return true;
	}

	public static boolean worksOn(ItemUseContext context) {
		World level = context.getWorld();
		BlockPos pos = context.getPos();
		BlockState state = level.getBlockState(pos);
		if (state.isIn(BlockTags.LOGS) || state.isIn(Blocks.GRASS_PATH))
			return true;
		return state.getToolModifiedState(level, pos, context.getPlayer(), context.getItem(), ToolType.AXE) != null
				|| state.getToolModifiedState(level, pos, context.getPlayer(), context.getItem(), ToolType.SHOVEL) != null;
	}

	private static boolean pathable(ItemUseContext context, BlockPos pos) {
		World level = context.getWorld();
		if (level.getBlockState(pos).getToolModifiedState(level, pos, context.getPlayer(), context.getItem(), ToolType.SHOVEL) == null)
			return false;
		Radiance.makeRoom(level, pos.up());
		return level.isAirBlock(pos.up());
	}

	private static void area(ItemUseContext context, ToolType tool, Direction face) {
		World level = context.getWorld();
		if (!SpaxerConfig.AREA.get() || level.isRemote() || !(context.getPlayer() instanceof ServerPlayerEntity) || context.getPlayer().isSneaking())
			return;
		ServerPlayerEntity player = (ServerPlayerEntity) context.getPlayer();
		BlockPos origin = context.getPos();
		for (BlockPos pos : SpaxerArea.plane(origin, face, SpaxerArea.radius(context.getItem()))) {
			if (pos.equals(origin))
				continue;
			if (tool == ToolType.SHOVEL && !pathable(context, pos))
				continue;
			BlockState modified = level.getBlockState(pos).getToolModifiedState(level, pos, player, context.getItem(), tool);
			if (modified != null && AreaUse.allowed(player, level, context.getHand(), pos, face, context.getItem()))
				level.setBlockState(pos, modified, 11);
		}
	}

	@Override
	public void addInformation(ItemStack stack, World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
		super.addInformation(stack, level, tooltip, flag);
		tooltip.add(new TranslationTextComponent("tooltip.spaxers.sneak"));
		tooltip.add(new TranslationTextComponent("tooltip.spaxers.preview"));
	}
}
