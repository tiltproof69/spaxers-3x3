package com.marvvinekk.spaxers.area;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.HandSide;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.Hand;
import net.minecraft.stats.Stats;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

public final class Whirlwind {
	public static final double RANGE = 16.0D;

	private Whirlwind() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.POWERS.get() && SpaxerConfig.WHIRLWIND.get() && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "WHIRLWIND") && SpaxerArea.level(stack, "whirlwind") > 0;
	}

	@Nullable
	public static LivingEntity target(PlayerEntity player) {
		return target(player, RANGE);
	}

	@Nullable
	static LivingEntity target(PlayerEntity player, double range) {
		Vector3d eye = SpaxerArea.eyes(player);
		Vector3d look = player.getLook(1.0F);
		Vector3d end = eye.add(look.scale(range));
		BlockRayTraceResult blocks = player.world.rayTraceBlocks(new RayTraceContext(eye, end, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player));
		if (blocks.getType() != RayTraceResult.Type.MISS)
			end = blocks.getHitVec();
		AxisAlignedBB search = player.getBoundingBox().expand(look.scale(range)).grow(1.0D);
		EntityRayTraceResult hit = ProjectileHelper.rayTraceEntities(player.world, player, eye, end, search, e -> canHit(player, e));
		return hit == null ? null : (LivingEntity) hit.getEntity();
	}

	static boolean canHit(PlayerEntity owner, net.minecraft.entity.Entity e) {
		return e instanceof LivingEntity && ((LivingEntity) e) != owner && ((LivingEntity) e).isAlive() && !e.isSpectator() && e.canBeCollidedWith() && !(e instanceof ArmorStandEntity)
				&& !(e instanceof TameableEntity && ((TameableEntity) e).isOwner(owner)) && !(e instanceof AbstractHorseEntity && owner.getUniqueID().equals(((AbstractHorseEntity) e).getOwnerUniqueId()))
				&& e.getLowestRidingEntity() != owner.getLowestRidingEntity() && !(e instanceof PlayerEntity && !owner.canAttackPlayer(((PlayerEntity) e)));
	}

	public static boolean tryThrow(ServerPlayerEntity player, ItemStack stack) {
		if (!hasIt(stack) || SpaxerArea.shieldFirst(player) || !Powers.ready(player, stack, Powers.WHIRLWIND))
			return false;
		LivingEntity target = target(player);
		if (target == null)
			return false;
		ServerWorld level = player.getServerWorld();
		boolean blazing = SpaxerArea.level(stack, "radiance") > 0;
		Vector3d from = handPosition(player);
		Vector3d aim = target.getPositionVec().add(0.0D, target.getHeight() * 0.5D, 0.0D);
		Vector3d to = aim.add(aim.subtract(from).normalize().scale(1.5D));
		float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * SpaxerConfig.WHIRLWIND_DAMAGE.get());
		WhirlwindEntity.spawn(level, player, stack, from, to, damage, blazing);
		level.playSound(null, player.getPosX(), player.getPosY(), player.getPosZ(), SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.0F, 0.75F);
		if (blazing)
			level.playSound(null, player.getPosX(), player.getPosY(), player.getPosZ(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.5F, 0.9F);
		Powers.cooldown(player, Powers.WHIRLWIND, SpaxerConfig.WHIRLWIND_COOLDOWN.get());
		player.addStat(Stats.ITEM_USED.get(stack.getItem()));
		stack.damageItem(SpaxerConfig.WHIRLWIND_COST.get(), player, e -> e.sendBreakAnimation(EquipmentSlotType.MAINHAND));
		player.swing(Hand.MAIN_HAND, true);
		return true;
	}

	private static Vector3d handPosition(PlayerEntity player) {
		Vector3d look = player.getLook(1.0F);
		Vector3d right = look.crossProduct(new Vector3d(0.0D, 1.0D, 0.0D));
		right = right.lengthSquared() < 1.0E-4D ? new Vector3d(1.0D, 0.0D, 0.0D) : right.normalize();
		double side = player.getPrimaryHand() == HandSide.RIGHT ? 0.38D : -0.38D;
		return SpaxerArea.eyes(player).add(look.scale(0.6D)).add(right.scale(side)).add(0.0D, -0.32D, 0.0D);
	}
}
