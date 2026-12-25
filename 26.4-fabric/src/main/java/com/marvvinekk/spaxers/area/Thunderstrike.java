package com.marvvinekk.spaxers.area;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;

import com.marvvinekk.spaxers.init.SpaxersBlocks;

public final class Thunderstrike {
	public static final double RANGE = 24.0D;
	private static final DustParticleOptions EMBER = new DustParticleOptions(0xFF2E14, 1.4F);

	private Thunderstrike() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.POWERS.get() && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.HAMMERS, "THUNDERSTRIKE") && SpaxerArea.level(stack, "thunderstrike") > 0;
	}

	@Nullable
	public static LivingEntity target(Player player) {
		return Whirlwind.target(player, RANGE);
	}

	public static boolean tryStrike(ServerPlayer player, ItemStack stack) {
		if (!hasIt(stack) || !Powers.ready(player, stack, Powers.THUNDERSTRIKE))
			return false;
		LivingEntity target = target(player);
		if (target == null)
			return false;
		ServerLevel level = player.level();
		boolean crimson = SpaxerArea.level(stack, "radiance") > 0;
		float damage = (float) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_DAMAGE" : "THUNDERSTRIKE_DAMAGE", crimson ? 50.0D : 30.0D);
		int cooldown = (int) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_COOLDOWN" : "THUNDERSTRIKE_COOLDOWN", crimson ? 90 : 60);
		int cost = (int) OwnerConfig.number(OwnerConfig.HAMMERS, crimson ? "CRIMSON_COST" : "THUNDERSTRIKE_COST", crimson ? 4 : 8);
		Vec3 from = handPosition(player);
		Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
		SpaxerBoltEntity.spawn(level, from, to, crimson);
		impact(level, from, to, crimson);
		if (level.getBlockState(BlockPos.containing(to)).isAir())
			level.setBlock(BlockPos.containing(to), SpaxersBlocks.SPAXER_LIGHT.get().defaultBlockState(), Radiance.QUIET);
		DamageSource source = level.damageSources().source(DamageTypes.LIGHTNING_BOLT, player);
		if (target.hurtServer(level, source, damage)) {
			target.knockback(crimson ? 1.0D : 0.5D, player.getX() - target.getX(), player.getZ() - target.getZ(), source, damage);
			if (crimson)
				target.igniteForSeconds(5);
		}
		Powers.cooldown(player, Powers.THUNDERSTRIKE, cooldown);
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		stack.hurtAndBreak(cost, player, EquipmentSlot.MAINHAND);
		player.swing(InteractionHand.MAIN_HAND, stack.getOrDefault(DataComponents.INTERACT_ANIMATION, SwingAnimation.DEFAULT), true);
		if (!player.isCreative() && !grounded(player)) {
			player.hurtServer(level, level.damageSources().magic(), crimson ? 1.0F : 2.0F);
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0D, player.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.05D);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.3F, 1.9F);
			player.sendOverlayMessage(Component.translatable("spaxers.thunderstrike.ungrounded"));
		}
		return true;
	}

	public static boolean grounded(Player player) {
		for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
			Identifier id = BuiltInRegistries.ITEM.getKey(player.getItemBySlot(slot).getItem());
			if (id != null && "minecraft".equals(id.getNamespace()) && (id.getPath().startsWith("iron_") || id.getPath().startsWith("chainmail_") || id.getPath().startsWith("copper_")))
				return true;
		}
		return false;
	}

	private static Vec3 handPosition(Player player) {
		Vec3 look = player.getViewVector(1.0F);
		Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
		right = right.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
		double side = player.getMainArm() == HumanoidArm.RIGHT ? 0.38D : -0.38D;
		return player.getEyePosition(1.0F).add(look.scale(0.6D)).add(right.scale(side)).add(0.0D, -0.32D, 0.0D);
	}

	private static void impact(ServerLevel level, Vec3 from, Vec3 to, boolean crimson) {
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, 8, 0.1D, 0.1D, 0.1D, 0.08D);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, crimson ? 30 : 20, 0.3D, 0.4D, 0.3D, 0.18D);
		level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, crimson ? 0xFFFF8A6A : 0xFFD8ECFF), to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		if (crimson) {
			level.sendParticles(ParticleTypes.FLAME, to.x, to.y, to.z, 30, 0.35D, 0.45D, 0.35D, 0.06D);
			level.sendParticles(ParticleTypes.LAVA, to.x, to.y, to.z, 8, 0.3D, 0.3D, 0.3D, 0.0D);
			level.sendParticles(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			for (int i = 0; i < 24; i++) {
				double a = Math.PI * 2.0D * i / 24.0D;
				level.sendParticles(EMBER, to.x + Math.cos(a) * 1.2D, to.y - 0.4D, to.z + Math.sin(a) * 1.2D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			}
		}
		level.playSound(null, from.x, from.y, from.z, SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.PLAYERS, crimson ? 0.9F : 0.8F, crimson ? 0.75F : 1.25F);
		level.playSound(null, to.x, to.y, to.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, crimson ? 0.7F : 0.55F, crimson ? 1.0F : 1.6F);
		level.playSound(null, to.x, to.y, to.z, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.PLAYERS, 0.45F, crimson ? 1.1F : 1.7F);
		if (crimson) {
			level.playSound(null, from.x, from.y, from.z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.55F, 0.8F);
			level.playSound(null, to.x, to.y, to.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.5F, 0.8F);
		}
	}
}
