package com.marvvinekk.spaxers.area;

import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.Hand;
import net.minecraft.stats.Stats;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

public final class Quake {
	public static final double RANGE = 12.0D;

	private Quake() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.POWERS.get() && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.SPADES, "QUAKE") && SpaxerArea.level(stack, "quake") > 0;
	}

	@Nullable
	public static LivingEntity target(PlayerEntity player) {
		return Whirlwind.target(player, RANGE);
	}

	public static boolean tryQuake(ServerPlayerEntity player, ItemStack stack) {
		if (!hasIt(stack) || !Powers.ready(player, stack, Powers.QUAKE))
			return false;
		LivingEntity target = target(player);
		if (target == null)
			return false;
		ServerWorld level = player.getServerWorld();
		boolean magma = SpaxerArea.level(stack, "radiance") > 0;
		double radius = OwnerConfig.number(OwnerConfig.SPADES, "QUAKE_RADIUS", 3.0D);
		float damage = (float) OwnerConfig.number(OwnerConfig.SPADES, "QUAKE_DAMAGE", 12.0D);
		Vector3d center = target.getPositionVec();
		for (LivingEntity victim : level.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(center, center).grow(radius, 2.0D, radius), e -> Whirlwind.canHit(player, e) && e.getDistanceSq(center) <= radius * radius)) {
			if (!victim.attackEntityFrom(DamageSource.causePlayerDamage(player), damage) && damage > 0.0F)
				continue;
			Vector3d motion = victim.getMotion();
			victim.setMotion(motion.x, Math.max(motion.y, 0.8D), motion.z);
			victim.velocityChanged = true;
			victim.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
			if (magma)
				victim.setFire(5);
		}
		erupt(level, center, radius, magma);
		Powers.cooldown(player, Powers.QUAKE, (int) OwnerConfig.number(OwnerConfig.SPADES, "QUAKE_COOLDOWN", 80));
		player.addStat(Stats.ITEM_USED.get(stack.getItem()));
		stack.damageItem((int) OwnerConfig.number(OwnerConfig.SPADES, "QUAKE_COST", 6), player, p -> p.sendBreakAnimation(EquipmentSlotType.MAINHAND));
		player.swing(Hand.MAIN_HAND, true);
		return true;
	}

	private static void erupt(ServerWorld level, Vector3d center, double radius, boolean magma) {
		BlockState state = level.getBlockState(new BlockPos(center).down());
		if (state.isAir())
			state = Blocks.DIRT.getDefaultState();
		BlockParticleData dust = new BlockParticleData(ParticleTypes.BLOCK, state);
		for (int i = 0; i < 32; i++) {
			double a = Math.PI * 2.0D * i / 32.0D;
			for (double r = 0.6D; r <= radius; r += 0.8D)
				level.spawnParticle(dust, center.x + Math.cos(a) * r, center.y + 0.1D, center.z + Math.sin(a) * r, 2, 0.1D, 0.3D, 0.1D, 0.15D);
		}
		level.spawnParticle(ParticleTypes.EXPLOSION, center.x, center.y + 0.3D, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		level.spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 0.2D, center.z, 8, radius * 0.4D, 0.1D, radius * 0.4D, 0.01D);
		if (magma) {
			level.spawnParticle(ParticleTypes.LAVA, center.x, center.y + 0.3D, center.z, 16, radius * 0.4D, 0.2D, radius * 0.4D, 0.0D);
			level.spawnParticle(ParticleTypes.FLAME, center.x, center.y + 0.3D, center.z, 40, radius * 0.5D, 0.3D, radius * 0.5D, 0.04D);
		}
		level.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.6F, 0.6F);
		level.playSound(null, center.x, center.y, center.z, SoundEvents.BLOCK_GRAVEL_BREAK, SoundCategory.PLAYERS, 1.0F, 0.6F);
		if (magma)
			level.playSound(null, center.x, center.y, center.z, SoundEvents.BLOCK_LAVA_POP, SoundCategory.PLAYERS, 1.0F, 0.8F);
	}
}
