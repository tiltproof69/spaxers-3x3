package com.marvvinekk.spaxers.area;

import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumHandSide;
import net.minecraft.stats.StatList;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

public final class Whirlwind {
	public static final double RANGE = 16.0D;

	private Whirlwind() {
	}

	public static boolean hasIt(ItemStack stack) {
		return SpaxerConfig.powers.enabled && SpaxerConfig.powers.whirlwind && SpaxerArea.isSpaxer(stack) && OwnerConfig.on(OwnerConfig.DOUBLE_AXES, "whirlwind.enabled") && SpaxerArea.level(stack, "whirlwind") > 0;
	}

	@Nullable
	public static EntityLivingBase target(EntityPlayer player) {
		World world = player.world;
		Vec3d eye = SpaxerArea.eyes(player);
		Vec3d look = player.getLook(1.0F);
		Vec3d end = eye.add(look.scale(RANGE));
		RayTraceResult blocks = world.rayTraceBlocks(eye, end, false, true, false);
		if (blocks != null && blocks.hitVec != null)
			end = blocks.hitVec;
		AxisAlignedBB search = player.getEntityBoundingBox().expand(look.x * RANGE, look.y * RANGE, look.z * RANGE).grow(1.0D);
		EntityLivingBase best = null;
		double bestDistance = eye.squareDistanceTo(end);
		for (Entity e : world.getEntitiesInAABBexcluding(player, search, e -> canHit(player, e))) {
			AxisAlignedBB box = e.getEntityBoundingBox().grow(e.getCollisionBorderSize());
			RayTraceResult hit = box.calculateIntercept(eye, end);
			double distance;
			if (box.contains(eye))
				distance = 0.0D;
			else if (hit != null)
				distance = eye.squareDistanceTo(hit.hitVec);
			else
				continue;
			if (distance < bestDistance) {
				best = (EntityLivingBase) e;
				bestDistance = distance;
			}
		}
		return best;
	}

	static boolean canHit(EntityPlayer owner, @Nullable Entity e) {
		return e instanceof EntityLivingBase && e != owner && e.isEntityAlive() && e.canBeCollidedWith() && !(e instanceof EntityArmorStand)
				&& !(e instanceof EntityTameable && ((EntityTameable) e).isOwner(owner)) && !(e instanceof AbstractHorse && owner.getUniqueID().equals(((AbstractHorse) e).getOwnerUniqueId()))
				&& e.getLowestRidingEntity() != owner.getLowestRidingEntity() && !(e instanceof EntityPlayer && (((EntityPlayer) e).isSpectator() || !owner.canAttackPlayer((EntityPlayer) e)));
	}

	public static boolean tryThrow(EntityPlayerMP player, ItemStack stack) {
		if (!hasIt(stack) || SpaxerArea.shieldFirst(player) || !Powers.ready(player, stack, Powers.WHIRLWIND))
			return false;
		EntityLivingBase target = target(player);
		if (target == null)
			return false;
		WorldServer world = player.getServerWorld();
		boolean blazing = SpaxerArea.level(stack, "radiance") > 0;
		Vec3d from = handPosition(player);
		Vec3d aim = target.getPositionVector().addVector(0.0D, target.height * 0.5D, 0.0D);
		Vec3d to = aim.add(aim.subtract(from).normalize().scale(1.5D));
		float damage = (float) (player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() * SpaxerConfig.powers.whirlwindDamageMultiplier);
		WhirlwindEntity.spawn(world, player, stack, from, to, damage, blazing);
		world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.6F);
		if (blazing)
			world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.5F, 0.9F);
		Powers.cooldown(player, Powers.WHIRLWIND, SpaxerConfig.powers.whirlwindCooldown);
		player.addStat(StatList.getObjectUseStats(stack.getItem()));
		stack.damageItem(SpaxerConfig.powers.whirlwindDurability, player);
		return true;
	}

	private static Vec3d handPosition(EntityPlayer player) {
		Vec3d look = player.getLook(1.0F);
		Vec3d right = look.crossProduct(new Vec3d(0.0D, 1.0D, 0.0D));
		right = right.lengthSquared() < 1.0E-4D ? new Vec3d(1.0D, 0.0D, 0.0D) : right.normalize();
		double side = player.getPrimaryHand() == EnumHandSide.RIGHT ? 0.38D : -0.38D;
		return SpaxerArea.eyes(player).add(look.scale(0.6D)).add(right.scale(side)).addVector(0.0D, -0.32D, 0.0D);
	}
}
