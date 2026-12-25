package com.marvvinekk.spaxers.area;


import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.HandSide;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.stats.Stats;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

import com.marvvinekk.spaxers.init.SpaxersBlocks;

public final class Thunderstrike {
	public static final double RANGE = 24.0D;
	private static final RedstoneParticleData EMBER = new RedstoneParticleData(1.0F, 0.18F, 0.08F, 1.4F);

	private Thunderstrike() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.POWERS.get() && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.HAMMERS, "THUNDERSTRIKE") && SpaxerArea.level(stack, "thunderstrike") > 0;
	}

	@Nullable
	public static LivingEntity target(PlayerEntity player) {
		return Whirlwind.target(player, RANGE);
	}

	public static boolean tryStrike(ServerPlayerEntity player, ItemStack stack) {
		if (!hasIt(stack) || !Powers.ready(player, stack, Powers.THUNDERSTRIKE))
			return false;
		LivingEntity target = target(player);
		if (target == null)
			return false;
		ServerWorld level = player.getServerWorld();
		boolean crimson = SpaxerArea.level(stack, "radiance") > 0;
		float damage = (float) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_DAMAGE" : "THUNDERSTRIKE_DAMAGE", crimson ? 50.0D : 30.0D);
		int cooldown = (int) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_COOLDOWN" : "THUNDERSTRIKE_COOLDOWN", crimson ? 90 : 60);
		int cost = (int) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_COST" : "THUNDERSTRIKE_COST", crimson ? 4 : 8);
		Vector3d from = handPosition(player);
		Vector3d to = target.getPositionVec().add(0.0D, target.getHeight() * 0.55D, 0.0D);
		SpaxerBoltEntity.spawn(level, from, to, crimson);
		impact(level, from, to, crimson);
		if (level.getBlockState(new BlockPos(to)).isAir())
			level.setBlockState(new BlockPos(to), SpaxersBlocks.SPAXER_LIGHT.get().getDefaultState(), Radiance.QUIET);
		DamageSource source = new EntityDamageSource("lightningBolt", player);
		if (target.attackEntityFrom(source, damage)) {
			target.applyKnockback(crimson ? 1.0F : 0.5F, player.getPosX() - target.getPosX(), player.getPosZ() - target.getPosZ());
			if (crimson)
				target.setFire(5);
		}
		Powers.cooldown(player, Powers.THUNDERSTRIKE, cooldown);
		player.addStat(Stats.ITEM_USED.get(stack.getItem()));
		stack.damageItem(cost, player, p -> p.sendBreakAnimation(EquipmentSlotType.MAINHAND));
		player.swing(Hand.MAIN_HAND, true);
		if (!player.isCreative() && !grounded(player)) {
			player.attackEntityFrom(DamageSource.MAGIC, crimson ? 1.0F : 2.0F);
			level.spawnParticle(ParticleTypes.FIREWORK, player.getPosX(), player.getPosY() + 1.0D, player.getPosZ(), 12, 0.3D, 0.5D, 0.3D, 0.05D);
			level.playSound(null, player.getPosX(), player.getPosY(), player.getPosZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.3F, 1.9F);
			player.sendStatusMessage(new TranslationTextComponent("spaxers.thunderstrike.ungrounded"), true);
		}
		return true;
	}

	public static boolean grounded(PlayerEntity player) {
		for (EquipmentSlotType slot : new EquipmentSlotType[] { EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET }) {
			ResourceLocation id = ForgeRegistries.ITEMS.getKey(player.getItemStackFromSlot(slot).getItem());
			if ("minecraft".equals(id.getNamespace()) && (id.getPath().startsWith("iron_") || id.getPath().startsWith("chainmail_")))
				return true;
		}
		return false;
	}

	private static Vector3d handPosition(PlayerEntity player) {
		Vector3d look = player.getLook(1.0F);
		Vector3d right = look.crossProduct(new Vector3d(0.0D, 1.0D, 0.0D));
		right = right.lengthSquared() < 1.0E-4D ? new Vector3d(1.0D, 0.0D, 0.0D) : right.normalize();
		double side = player.getPrimaryHand() == HandSide.RIGHT ? 0.38D : -0.38D;
		return SpaxerArea.eyes(player).add(look.scale(0.6D)).add(right.scale(side)).add(0.0D, -0.32D, 0.0D);
	}

	private static void impact(ServerWorld level, Vector3d from, Vector3d to, boolean crimson) {
		level.spawnParticle(ParticleTypes.FIREWORK, from.x, from.y, from.z, 8, 0.1D, 0.1D, 0.1D, 0.08D);
		level.spawnParticle(ParticleTypes.FIREWORK, to.x, to.y, to.z, crimson ? 30 : 20, 0.3D, 0.4D, 0.3D, 0.18D);
		level.spawnParticle(ParticleTypes.FLASH, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		if (crimson) {
			level.spawnParticle(ParticleTypes.FLAME, to.x, to.y, to.z, 30, 0.35D, 0.45D, 0.35D, 0.06D);
			level.spawnParticle(ParticleTypes.LAVA, to.x, to.y, to.z, 8, 0.3D, 0.3D, 0.3D, 0.0D);
			level.spawnParticle(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			for (int i = 0; i < 24; i++) {
				double a = Math.PI * 2.0D * i / 24.0D;
				level.spawnParticle(EMBER, to.x + Math.cos(a) * 1.2D, to.y - 0.4D, to.z + Math.sin(a) * 1.2D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			}
		}
		level.playSound(null, from.x, from.y, from.z, SoundEvents.BLOCK_CONDUIT_ATTACK_TARGET, SoundCategory.PLAYERS, crimson ? 0.9F : 0.8F, crimson ? 0.75F : 1.25F);
		level.playSound(null, to.x, to.y, to.z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, crimson ? 0.7F : 0.55F, crimson ? 1.0F : 1.6F);
		level.playSound(null, to.x, to.y, to.z, SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT, SoundCategory.PLAYERS, 0.45F, crimson ? 1.1F : 1.7F);
		if (crimson) {
			level.playSound(null, from.x, from.y, from.z, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.55F, 0.8F);
			level.playSound(null, to.x, to.y, to.z, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 0.5F, 0.8F);
		}
	}
}
