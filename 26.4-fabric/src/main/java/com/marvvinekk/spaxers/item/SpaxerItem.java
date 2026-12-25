package com.marvvinekk.spaxers.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.function.Consumer;
import java.util.List;

import com.marvvinekk.spaxers.area.ToolTransforms;
import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.area.Radiance;

public class SpaxerItem extends Item {
	public static final TagKey<Block> MINEABLE = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("spaxers", "mineable/spaxer"));

	public SpaxerItem(SpaxerTier tier, Item.Properties properties) {
		super((tier.fireResistant() ? properties.fireResistant() : properties).tool(tier.tier(), MINEABLE, tier.attackDamage(), SpaxerTier.ATTACK_SPEED, 5.0F));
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
		Direction face = context.getClickedFace();
		Holder<BlockTransformer> axe = ToolTransforms.vanilla(level, BlockTransformers.AXE);
		Holder<BlockTransformer> shovel = ToolTransforms.vanilla(level, BlockTransformers.SHOVEL);
		boolean strip = ToolTransforms.result(level, origin, face, axe, SoundEvents.AXE_STRIP.unwrapKey().orElseThrow()) != null;
		if (!strip && face != Direction.DOWN && level.getBlockState(origin).is(BlockTags.TURNS_INTO_DIRT_PATH))
			Radiance.makeRoom(level, origin.above());
		boolean flatten = !strip && ToolTransforms.result(level, origin, face, shovel, SoundEvents.SHOVEL_FLATTEN.unwrapKey().orElseThrow()) != null;
		InteractionResult result = axe.value().transformBlock(context);
		if (!result.consumesAction())
			result = shovel.value().transformBlock(context);
		if (result.consumesAction() && strip)
			area(context, axe, SoundEvents.AXE_STRIP.unwrapKey().orElseThrow(), face);
		else if (result.consumesAction() && flatten)
			area(context, shovel, SoundEvents.SHOVEL_FLATTEN.unwrapKey().orElseThrow(), Direction.UP);
		return result;
	}

	public static boolean worksOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (state.is(BlockTags.LOGS) || state.is(BlockTags.TURNS_INTO_DIRT_PATH) || state.is(Blocks.DIRT_PATH))
			return true;
		Holder<BlockTransformer> axe = ToolTransforms.vanilla(level, BlockTransformers.AXE);
		for (ResourceKey<SoundEvent> sound : List.of(SoundEvents.AXE_STRIP.unwrapKey().orElseThrow(), SoundEvents.AXE_SCRAPE.unwrapKey().orElseThrow(), SoundEvents.AXE_WAX_OFF.unwrapKey().orElseThrow()))
			if (ToolTransforms.result(level, pos, context.getClickedFace(), axe, sound) != null)
				return true;
		return false;
	}

	private static void area(UseOnContext context, Holder<BlockTransformer> transformer, ResourceKey<SoundEvent> sound, Direction face) {
		Level level = context.getLevel();
		if (!SpaxerConfig.AREA.get() || level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown())
			return;
		BlockPos origin = context.getClickedPos();
		for (BlockPos pos : SpaxerArea.plane(origin, face, SpaxerArea.radius(context.getItemInHand()))) {
			if (pos.equals(origin))
				continue;
			if (sound == SoundEvents.SHOVEL_FLATTEN.unwrapKey().orElseThrow())
				Radiance.makeRoom(level, pos.above());
			BlockState modified = ToolTransforms.result(level, pos, face, transformer, sound);
			if (modified != null && AreaUse.allowed(player, level, context.getHand(), pos, face, context.getItemInHand()))
				level.setBlock(pos, modified, 11);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		tooltip.accept(Component.translatable("tooltip.spaxers.sneak"));
		tooltip.accept(Component.translatable("tooltip.spaxers.preview"));
	}
}
