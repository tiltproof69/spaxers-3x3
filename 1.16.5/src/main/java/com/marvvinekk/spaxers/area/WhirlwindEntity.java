package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.lang.ref.WeakReference;

import com.marvvinekk.spaxers.init.SpaxersEntities;

public class WhirlwindEntity extends Entity {
	private static final double SPEED = 1.1D;
	private static final DataParameter<Float> DX = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DY = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DZ = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Integer> OUT = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.VARINT);
	private static final DataParameter<ItemStack> ITEM = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.ITEMSTACK);
	private static final DataParameter<Boolean> BLAZING = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Integer> OWNER = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.VARINT);
	private static final List<WeakReference<WhirlwindEntity>> FLYING = new ArrayList<>();
	private final Set<Integer> hit = new HashSet<>();
	private ServerPlayerEntity owner;
	private float damage;

	public WhirlwindEntity(EntityType<? extends WhirlwindEntity> type, World level) {
		super(type, level);
		this.noClip = true;
	}

	public static void spawn(ServerWorld level, ServerPlayerEntity owner, ItemStack stack, Vector3d from, Vector3d to, float damage, boolean blazing) {
		WhirlwindEntity axe = new WhirlwindEntity(SpaxersEntities.WHIRLWIND.get(), level);
		axe.setLocationAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
		Vector3d offset = to.subtract(from);
		axe.dataManager.set(DX, (float) offset.x);
		axe.dataManager.set(DY, (float) offset.y);
		axe.dataManager.set(DZ, (float) offset.z);
		axe.dataManager.set(OUT, Math.max(3, MathHelper.ceil(offset.length() / SPEED)));
		axe.dataManager.set(ITEM, ItemHandlerHelper.copyStackWithSize(stack, 1));
		axe.dataManager.set(BLAZING, blazing);
		axe.dataManager.set(OWNER, owner.getEntityId());
		axe.owner = owner;
		axe.damage = damage;
		level.addEntity(axe);
	}

	public Vector3d offset() {
		return new Vector3d(this.dataManager.get(DX), this.dataManager.get(DY), this.dataManager.get(DZ));
	}

	public ItemStack item() {
		return this.dataManager.get(ITEM);
	}

	public boolean blazing() {
		return this.dataManager.get(BLAZING);
	}

	public double progress(float partialTick) {
		double t = this.ticksExisted + partialTick;
		int out = this.dataManager.get(OUT);
		return t <= out ? t / out : Math.max(0.0D, 1.0D - (t - out) / out);
	}

	@Override
	protected void registerData() {
		this.dataManager.register(DX, 0.0F);
		this.dataManager.register(DY, 0.0F);
		this.dataManager.register(DZ, 0.0F);
		this.dataManager.register(OUT, 10);
		this.dataManager.register(ITEM, ItemStack.EMPTY);
		this.dataManager.register(BLAZING, false);
		this.dataManager.register(OWNER, 0);
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> key) {
		super.notifyDataManagerChange(key);
		if (OWNER.equals(key) && this.world.isRemote)
			FLYING.add(new WeakReference<>(this));
	}

	public static boolean isAway(LivingEntity holder, ItemStack stack) {
		if (FLYING.isEmpty() || !SpaxerArea.isSpaxer(stack))
			return false;
		FLYING.removeIf(axe -> axe.get() == null || axe.get().removed);
		for (WeakReference<WhirlwindEntity> flying : FLYING) {
			WhirlwindEntity axe = flying.get();
			if (axe != null && axe.world == holder.world && axe.dataManager.get(OWNER) == holder.getEntityId() && axe.isSame(stack))
				return true;
		}
		return false;
	}

	private boolean isSame(ItemStack stack) {
		return stack.getItem() == item().getItem() && stack.getEnchantmentTagList().equals(item().getEnchantmentTagList()) && stack.getDisplayName().equals(item().getDisplayName());
	}

	@Override
	public void tick() {
		super.tick();
		if (this.world instanceof ServerWorld)
			serverTick((ServerWorld) this.world);
	}

	private void serverTick(ServerWorld level) {
		int out = this.dataManager.get(OUT);
		if (this.owner == null || !this.owner.isAlive() || this.owner.world != level || this.ticksExisted > out * 2) {
			if (this.owner != null && this.ticksExisted > out * 2)
				level.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ITEM_TRIDENT_RETURN, SoundCategory.PLAYERS, 0.8F, 1.1F);
			this.remove();
			return;
		}
		Vector3d point = this.getPositionVec().add(offset().scale(progress(0.0F)));
		for (LivingEntity target : level.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(point, point).grow(0.8D), e -> Whirlwind.canHit(this.owner, e))) {
			if (!this.hit.add(target.getEntityId()))
				continue;
			boolean landed = target.attackEntityFrom(DamageSource.causePlayerDamage(this.owner), this.damage);
			if (blazing() && (landed || this.damage <= 0.0F))
				target.setFire(5);
			level.spawnParticle(ParticleTypes.SWEEP_ATTACK, target.getPosX(), target.getPosYHeight(0.5D), target.getPosZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
			level.playSound(null, target.getPosX(), target.getPosY(), target.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.9F, 1.1F);
		}
		if (blazing())
			level.spawnParticle(ParticleTypes.FLAME, point.x, point.y, point.z, 3, 0.15D, 0.15D, 0.15D, 0.01D);
		else if (this.ticksExisted % 2 == 0)
			level.spawnParticle(ParticleTypes.CRIT, point.x, point.y, point.z, 2, 0.1D, 0.1D, 0.1D, 0.05D);
		if (this.ticksExisted % 5 == 0)
			level.playSound(null, point.x, point.y, point.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.35F, 1.6F);
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return new AxisAlignedBB(this.getPositionVec(), this.getPositionVec().add(offset())).grow(1.0D);
	}

	@Override
	protected void readAdditional(CompoundNBT tag) {
	}

	@Override
	protected void writeAdditional(CompoundNBT tag) {
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
