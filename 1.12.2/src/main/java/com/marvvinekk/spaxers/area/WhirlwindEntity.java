package com.marvvinekk.spaxers.area;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.Entity;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.lang.ref.WeakReference;

public class WhirlwindEntity extends Entity {
	private static final double SPEED = 1.1D;
	private static final DataParameter<Float> DX = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DY = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> DZ = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.FLOAT);
	private static final DataParameter<Integer> OUT = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.VARINT);
	private static final DataParameter<ItemStack> ITEM = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.ITEM_STACK);
	private static final DataParameter<Boolean> BLAZING = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Integer> OWNER = EntityDataManager.createKey(WhirlwindEntity.class, DataSerializers.VARINT);
	private static final List<WeakReference<WhirlwindEntity>> FLYING = new ArrayList<>();
	private final Set<Integer> hit = new HashSet<>();
	private EntityPlayerMP owner;
	private float damage;

	public WhirlwindEntity(World world) {
		super(world);
		this.noClip = true;
		this.isImmuneToFire = true;
		this.ignoreFrustumCheck = true;
		this.setSize(0.5F, 0.5F);
	}

	public static void spawn(WorldServer world, EntityPlayerMP owner, ItemStack stack, Vec3d from, Vec3d to, float damage, boolean blazing) {
		WhirlwindEntity axe = new WhirlwindEntity(world);
		axe.setLocationAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
		Vec3d offset = to.subtract(from);
		axe.dataManager.set(DX, (float) offset.x);
		axe.dataManager.set(DY, (float) offset.y);
		axe.dataManager.set(DZ, (float) offset.z);
		axe.dataManager.set(OUT, Math.max(3, MathHelper.ceil(offset.lengthVector() / SPEED)));
		axe.dataManager.set(ITEM, ItemHandlerHelper.copyStackWithSize(stack, 1));
		axe.dataManager.set(BLAZING, blazing);
		axe.dataManager.set(OWNER, owner.getEntityId());
		axe.owner = owner;
		axe.damage = damage;
		world.spawnEntity(axe);
	}

	public Vec3d offset() {
		return new Vec3d(this.dataManager.get(DX), this.dataManager.get(DY), this.dataManager.get(DZ));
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
	protected void entityInit() {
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

	public static boolean isAway(EntityLivingBase holder, ItemStack stack) {
		if (FLYING.isEmpty() || !SpaxerArea.isSpaxer(stack))
			return false;
		FLYING.removeIf(axe -> axe.get() == null || axe.get().isDead);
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
	public void onUpdate() {
		super.onUpdate();
		if (this.world instanceof WorldServer)
			serverTick((WorldServer) this.world);
	}

	private void serverTick(WorldServer world) {
		int out = this.dataManager.get(OUT);
		if (this.owner == null || !this.owner.isEntityAlive() || this.owner.world != world || this.ticksExisted > out * 2) {
			if (this.owner != null && this.ticksExisted > out * 2)
				world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.8F, 0.8F);
			this.setDead();
			return;
		}
		Vec3d point = this.getPositionVector().add(offset().scale(progress(0.0F)));
		for (EntityLivingBase target : world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(point, point).grow(0.8D), e -> Whirlwind.canHit(this.owner, e))) {
			if (!this.hit.add(target.getEntityId()))
				continue;
			boolean landed = target.attackEntityFrom(DamageSource.causePlayerDamage(this.owner), this.damage);
			if (blazing() && (landed || this.damage <= 0.0F))
				target.setFire(5);
			world.spawnParticle(EnumParticleTypes.SWEEP_ATTACK, target.posX, target.posY + target.height * 0.5D, target.posZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			world.playSound(null, target.posX, target.posY, target.posZ, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.9F, 1.1F);
		}
		if (blazing())
			world.spawnParticle(EnumParticleTypes.FLAME, point.x, point.y, point.z, 3, 0.15D, 0.15D, 0.15D, 0.01D);
		else if (this.ticksExisted % 2 == 0)
			world.spawnParticle(EnumParticleTypes.CRIT, point.x, point.y, point.z, 2, 0.1D, 0.1D, 0.1D, 0.05D);
		if (this.ticksExisted % 5 == 0)
			world.playSound(null, point.x, point.y, point.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.35F, 1.6F);
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return new AxisAlignedBB(this.getPositionVector(), this.getPositionVector().add(offset())).grow(1.0D);
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return distance < 16384.0D;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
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
