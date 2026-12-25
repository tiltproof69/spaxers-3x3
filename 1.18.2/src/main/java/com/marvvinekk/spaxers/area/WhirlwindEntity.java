package com.marvvinekk.spaxers.area;

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.lang.ref.WeakReference;

import com.marvvinekk.spaxers.init.SpaxersEntities;

public class WhirlwindEntity extends Entity {
	private static final double SPEED = 1.1D;
	private static final EntityDataAccessor<Float> DX = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DY = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DZ = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> OUT = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Boolean> BLAZING = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(WhirlwindEntity.class, EntityDataSerializers.INT);
	private static final List<WeakReference<WhirlwindEntity>> FLYING = new ArrayList<>();
	private final Set<Integer> hit = new HashSet<>();
	private ServerPlayer owner;
	private float damage;

	public WhirlwindEntity(EntityType<? extends WhirlwindEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public static void spawn(ServerLevel level, ServerPlayer owner, ItemStack stack, Vec3 from, Vec3 to, float damage, boolean blazing) {
		WhirlwindEntity axe = new WhirlwindEntity(SpaxersEntities.WHIRLWIND.get(), level);
		axe.moveTo(from.x, from.y, from.z, 0.0F, 0.0F);
		Vec3 offset = to.subtract(from);
		axe.entityData.set(DX, (float) offset.x);
		axe.entityData.set(DY, (float) offset.y);
		axe.entityData.set(DZ, (float) offset.z);
		axe.entityData.set(OUT, Math.max(3, Mth.ceil(offset.length() / SPEED)));
		axe.entityData.set(ITEM, ItemHandlerHelper.copyStackWithSize(stack, 1));
		axe.entityData.set(BLAZING, blazing);
		axe.entityData.set(OWNER, owner.getId());
		axe.owner = owner;
		axe.damage = damage;
		level.addFreshEntity(axe);
	}

	public Vec3 offset() {
		return new Vec3(this.entityData.get(DX), this.entityData.get(DY), this.entityData.get(DZ));
	}

	public ItemStack item() {
		return this.entityData.get(ITEM);
	}

	public boolean blazing() {
		return this.entityData.get(BLAZING);
	}

	public double progress(float partialTick) {
		double t = this.tickCount + partialTick;
		int out = this.entityData.get(OUT);
		return t <= out ? t / out : Math.max(0.0D, 1.0D - (t - out) / out);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(DX, 0.0F);
		this.entityData.define(DY, 0.0F);
		this.entityData.define(DZ, 0.0F);
		this.entityData.define(OUT, 10);
		this.entityData.define(ITEM, ItemStack.EMPTY);
		this.entityData.define(BLAZING, false);
		this.entityData.define(OWNER, 0);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (OWNER.equals(key) && this.level.isClientSide())
			FLYING.add(new WeakReference<>(this));
	}

	public static boolean isAway(LivingEntity holder, ItemStack stack) {
		if (FLYING.isEmpty() || !SpaxerArea.isSpaxer(stack))
			return false;
		FLYING.removeIf(axe -> axe.get() == null || axe.get().isRemoved());
		for (WeakReference<WhirlwindEntity> flying : FLYING) {
			WhirlwindEntity axe = flying.get();
			if (axe != null && axe.level == holder.level && axe.entityData.get(OWNER) == holder.getId() && axe.isSame(stack))
				return true;
		}
		return false;
	}

	private boolean isSame(ItemStack stack) {
		return stack.is(item().getItem()) && stack.getEnchantmentTags().equals(item().getEnchantmentTags()) && stack.getHoverName().equals(item().getHoverName());
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level instanceof ServerLevel level)
			serverTick(level);
	}

	private void serverTick(ServerLevel level) {
		int out = this.entityData.get(OUT);
		if (this.owner == null || !this.owner.isAlive() || this.owner.level != level || this.tickCount > out * 2) {
			if (this.owner != null && this.tickCount > out * 2)
				level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.8F, 1.1F);
			this.discard();
			return;
		}
		Vec3 point = this.position().add(offset().scale(progress(0.0F)));
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(0.8D), e -> Whirlwind.canHit(this.owner, e))) {
			if (!this.hit.add(target.getId()))
				continue;
			boolean landed = target.hurt(DamageSource.playerAttack(this.owner), this.damage);
			if (blazing() && (landed || this.damage <= 0.0F))
				target.setSecondsOnFire(5);
			level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5D), target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
			level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.1F);
		}
		if (blazing())
			level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 3, 0.15D, 0.15D, 0.15D, 0.01D);
		else if (this.tickCount % 2 == 0)
			level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 2, 0.1D, 0.1D, 0.1D, 0.05D);
		if (this.tickCount % 5 == 0)
			level.playSound(null, point.x, point.y, point.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.35F, 1.6F);
	}

	@Override
	public AABB getBoundingBoxForCulling() {
		return new AABB(this.position(), this.position().add(offset())).inflate(1.0D);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return new ClientboundAddEntityPacket(this);
	}
}
