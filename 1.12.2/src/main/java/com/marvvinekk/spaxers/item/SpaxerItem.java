package com.marvvinekk.spaxers.item;

import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumActionResult;
import net.minecraft.item.ItemTool;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.init.Blocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.resources.I18n;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Collections;

import com.marvvinekk.spaxers.init.SpaxersTabs;
import com.marvvinekk.spaxers.area.SpaxerConfig;
import com.marvvinekk.spaxers.area.SpaxerBreaking;
import com.marvvinekk.spaxers.area.SpaxerArea;
import com.marvvinekk.spaxers.area.AreaUse;
import com.marvvinekk.spaxers.SpaxersMod;

public class SpaxerItem extends ItemTool {
	public SpaxerItem(SpaxerTier tier) {
		super(tier.attackDamage(), SpaxerTier.ATTACK_SPEED, tier.tier(), Collections.emptySet());
		int level = tier.tier().getHarvestLevel();
		setHarvestLevel("pickaxe", level);
		setHarvestLevel("axe", level);
		setHarvestLevel("shovel", level);
		setUnlocalizedName(SpaxersMod.MODID + "." + tier.id());
		setRegistryName(SpaxersMod.MODID, tier.id());
		setCreativeTab(CreativeTabs.TOOLS);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, IBlockState state) {
		return SpaxerArea.isSpaxerBlock(state) ? this.efficiency : super.getDestroySpeed(stack, state);
	}

	@Override
	public boolean canHarvestBlock(IBlockState state) {
		Block block = state.getBlock();
		int level = this.toolMaterial.getHarvestLevel();
		if (block == Blocks.OBSIDIAN)
			return level >= 3;
		if (block == Blocks.DIAMOND_BLOCK || block == Blocks.DIAMOND_ORE || block == Blocks.EMERALD_BLOCK || block == Blocks.EMERALD_ORE || block == Blocks.GOLD_BLOCK
				|| block == Blocks.GOLD_ORE || block == Blocks.REDSTONE_ORE || block == Blocks.LIT_REDSTONE_ORE)
			return level >= 2;
		if (block == Blocks.IRON_BLOCK || block == Blocks.IRON_ORE || block == Blocks.LAPIS_BLOCK || block == Blocks.LAPIS_ORE)
			return level >= 1;
		Material material = state.getMaterial();
		return material == Material.ROCK || material == Material.IRON || material == Material.ANVIL || block == Blocks.SNOW_LAYER || block == Blocks.SNOW || block == Blocks.WEB;
	}

	@Override
	protected boolean isInCreativeTab(CreativeTabs tab) {
		return SpaxersTabs.shows(tab);
	}

	@Override
	public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase entity) {
		boolean result = super.onBlockDestroyed(stack, world, state, pos, entity);
		SpaxerBreaking.afterMine(world, pos, entity, stack);
		return result;
	}

	@Override
	public boolean canDisableShield(ItemStack stack, ItemStack shield, EntityLivingBase entity, EntityLivingBase attacker) {
		return true;
	}

	public static boolean worksOn(IBlockState state) {
		return state.getBlock() == Blocks.GRASS || state.getBlock() == Blocks.GRASS_PATH;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos origin, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem(hand);
		if (facing == EnumFacing.DOWN || !world.isAirBlock(origin.up()) || world.getBlockState(origin).getBlock() != Blocks.GRASS || !player.canPlayerEdit(origin, facing, stack))
			return EnumActionResult.PASS;
		world.playSound(player, origin, SoundEvents.ITEM_SHOVEL_FLATTEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
		if (!world.isRemote) {
			world.setBlockState(origin, Blocks.GRASS_PATH.getDefaultState(), 11);
			if (!player.isSneaking() && SpaxerConfig.area.enabled && player instanceof EntityPlayerMP)
				for (BlockPos pos : SpaxerArea.plane(origin, EnumFacing.UP, SpaxerArea.radius(stack))) {
					if (pos.equals(origin) || !world.isAirBlock(pos.up()) || world.getBlockState(pos).getBlock() != Blocks.GRASS || !AreaUse.allowed((EntityPlayerMP) player, world, hand, pos, EnumFacing.UP, stack))
						continue;
					world.setBlockState(pos, Blocks.GRASS_PATH.getDefaultState(), 11);
				}
			stack.damageItem(1, player);
		}
		return EnumActionResult.SUCCESS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		super.addInformation(stack, world, tooltip, flag);
		tooltip.add(I18n.format("tooltip.spaxers.sneak"));
		tooltip.add(I18n.format("tooltip.spaxers.preview"));
	}
}
