package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;

import com.marvvinekk.spaxers.init.SpaxersEntities;

public class SpaxerBoltEntity extends Entity {
	public static final int LIFETIME = 8;
	private static final DataParameter<Float> DX = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DY = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DZ = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Boolean> CRIMSON = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.BOOLEAN);

	public SpaxerBoltEntity(EntityType<? extends SpaxerBoltEntity> type, World level) {
		super(type, level);
		this.noClip = true;
	}

	public static void spawn(ServerWorld level, Vector3d from, Vector3d to, boolean crimson) {
		SpaxerBoltEntity bolt = new SpaxerBoltEntity(SpaxersEntities.BOLT.get(), level);
		bolt.setLocationAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
		bolt.dataManager.set(DX, (float) (to.x - from.x));
		bolt.dataManager.set(DY, (float) (to.y - from.y));
		bolt.dataManager.set(DZ, (float) (to.z - from.z));
		bolt.dataManager.set(CRIMSON, crimson);
		level.addEntity(bolt);
	}

	public Vector3d offset() {
		return new Vector3d(this.dataManager.get(DX), this.dataManager.get(DY), this.dataManager.get(DZ));
	}

	public boolean crimson() {
		return this.dataManager.get(CRIMSON);
	}

	@Override
	protected void registerData() {
		this.dataManager.register(DX, 0.0F);
		this.dataManager.register(DY, 0.0F);
		this.dataManager.register(DZ, 0.0F);
		this.dataManager.register(CRIMSON, false);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.world.isRemote() && this.ticksExisted > LIFETIME)
			this.remove();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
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
