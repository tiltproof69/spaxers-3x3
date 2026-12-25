package com.marvvinekk.spaxers.area;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import com.marvvinekk.spaxers.init.SpaxersEntities;

public class SpaxerBoltEntity extends Entity {
	public static final int LIFETIME = 8;
	private static final EntityDataAccessor<Float> DX = SynchedEntityData.defineId(SpaxerBoltEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DY = SynchedEntityData.defineId(SpaxerBoltEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DZ = SynchedEntityData.defineId(SpaxerBoltEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> CRIMSON = SynchedEntityData.defineId(SpaxerBoltEntity.class, EntityDataSerializers.BOOLEAN);

	public SpaxerBoltEntity(EntityType<? extends SpaxerBoltEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public static void spawn(ServerLevel level, Vec3 from, Vec3 to, boolean crimson) {
		SpaxerBoltEntity bolt = new SpaxerBoltEntity(SpaxersEntities.BOLT.get(), level);
		bolt.snapTo(from.x, from.y, from.z, 0.0F, 0.0F);
		bolt.entityData.set(DX, (float) (to.x - from.x));
		bolt.entityData.set(DY, (float) (to.y - from.y));
		bolt.entityData.set(DZ, (float) (to.z - from.z));
		bolt.entityData.set(CRIMSON, crimson);
		level.addFreshEntity(bolt);
	}

	public Vec3 offset() {
		return new Vec3(this.entityData.get(DX), this.entityData.get(DY), this.entityData.get(DZ));
	}

	public boolean crimson() {
		return this.entityData.get(CRIMSON);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DX, 0.0F);
		builder.define(DY, 0.0F);
		builder.define(DZ, 0.0F);
		builder.define(CRIMSON, false);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide() && this.tickCount > LIFETIME)
			this.discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
