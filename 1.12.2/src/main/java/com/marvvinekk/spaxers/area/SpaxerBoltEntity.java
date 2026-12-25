package com.marvvinekk.spaxers.area;

import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.DamageSource;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;

public class SpaxerBoltEntity extends Entity {
	public static final int LIFETIME = 8;
	private static final DataParameter<Float> DX = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DY = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DZ = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Boolean> CRIMSON = EntityDataManager.createKey(SpaxerBoltEntity.class, DataSerializers.BOOLEAN);

	public SpaxerBoltEntity(World world) {
		super(world);
		this.noClip = true;
		this.isImmuneToFire = true;
		this.setSize(0.2F, 0.2F);
	}

	public static void spawn(World world, Vec3d from, Vec3d to, boolean crimson) {
		SpaxerBoltEntity bolt = new SpaxerBoltEntity(world);
		bolt.setLocationAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
		bolt.dataManager.set(DX, (float) (to.x - from.x));
		bolt.dataManager.set(DY, (float) (to.y - from.y));
		bolt.dataManager.set(DZ, (float) (to.z - from.z));
		bolt.dataManager.set(CRIMSON, crimson);
		world.spawnEntity(bolt);
	}

	public Vec3d offset() {
		return new Vec3d(this.dataManager.get(DX), this.dataManager.get(DY), this.dataManager.get(DZ));
	}

	public boolean crimson() {
		return this.dataManager.get(CRIMSON);
	}

	@Override
	protected void entityInit() {
		this.dataManager.register(DX, 0.0F);
		this.dataManager.register(DY, 0.0F);
		this.dataManager.register(DZ, 0.0F);
		this.dataManager.register(CRIMSON, false);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!this.world.isRemote && this.ticksExisted > LIFETIME)
			this.setDead();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return distance < 16384.0D;
	}

	@Override
	public boolean writeToNBTOptional(NBTTagCompound tag) {
		return false;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound tag) {
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound tag) {
	}
}
