package com.marvvinekk.spaxers.area;

import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

import org.jetbrains.annotations.Nullable;

public final class Whirlwind {
	public static final double RANGE = 16.0D;

	private Whirlwind() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.POWERS.get() && SpaxerConfig.WHIRLWIND.get() && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "WHIRLWIND") && SpaxerArea.level(stack, "whirlwind") > 0;
	}

	@Nullable
	public static LivingEntity target(Player player) {
		return target(player, RANGE);
	}

	@Nullable
	static LivingEntity target(Player player, double range) {
		Vec3 eye = player.getEyePosition(1.0F);
		Vec3 look = player.getViewVector(1.0F);
		Vec3 end = eye.add(look.scale(range));
		BlockHitResult blocks = player.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (blocks.getType() != HitResult.Type.MISS)
			end = blocks.getLocation();
		AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0D);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, search, e -> canHit(player, e), eye.distanceToSqr(end));
		return hit == null ? null : (LivingEntity) hit.getEntity();
	}

	static boolean canHit(Player owner, net.minecraft.world.entity.Entity e) {
		return e instanceof LivingEntity living && living != owner && living.isAlive() && !e.isSpectator() && e.isPickable() && !(e instanceof ArmorStand)
				&& !(e instanceof TamableAnimal pet && pet.isOwnedBy(owner)) && !(e instanceof OwnableEntity owned && owner.getUUID().equals(owned.getOwnerUUID()))
				&& !(e instanceof AbstractHorse horse && owner.getUUID().equals(horse.getOwnerUUID())) && e.getRootVehicle() != owner.getRootVehicle() && !(e instanceof Player other && !owner.canHarmPlayer(other));
	}

	public static boolean tryThrow(ServerPlayer player, ItemStack stack) {
		if (!hasIt(stack) || SpaxerArea.shieldFirst(player) || !Powers.ready(player, stack, Powers.WHIRLWIND))
			return false;
		LivingEntity target = target(player);
		if (target == null)
			return false;
		ServerLevel level = player.getLevel();
		boolean blazing = SpaxerArea.level(stack, "radiance") > 0;
		Vec3 from = handPosition(player);
		Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
		Vec3 to = aim.add(aim.subtract(from).normalize().scale(1.5D));
		float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * SpaxerConfig.WHIRLWIND_DAMAGE.get());
		WhirlwindEntity.spawn(level, player, stack, from, to, damage, blazing);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 0.75F);
		if (blazing)
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5F, 0.9F);
		Powers.cooldown(player, Powers.WHIRLWIND, SpaxerConfig.WHIRLWIND_COOLDOWN.get());
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		stack.hurtAndBreak(SpaxerConfig.WHIRLWIND_COST.get(), player, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		player.swing(InteractionHand.MAIN_HAND, true);
		return true;
	}

	private static Vec3 handPosition(Player player) {
		Vec3 look = player.getViewVector(1.0F);
		Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
		right = right.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
		double side = player.getMainArm() == HumanoidArm.RIGHT ? 0.38D : -0.38D;
		return player.getEyePosition(1.0F).add(look.scale(0.6D)).add(right.scale(side)).add(0.0D, -0.32D, 0.0D);
	}
}
