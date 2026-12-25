package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

import com.marvvinekk.spaxers.area.WhirlwindEntity;
import com.marvvinekk.spaxers.area.SpaxerBoltEntity;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SpaxersMod.MODID);
	public static final RegistryObject<EntityType<WhirlwindEntity>> WHIRLWIND = REGISTRY.register("whirlwind",
			() -> EntityType.Builder.<WhirlwindEntity>of(WhirlwindEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build("whirlwind"));
	public static final RegistryObject<EntityType<SpaxerBoltEntity>> BOLT = REGISTRY.register("spaxer_bolt",
			() -> EntityType.Builder.<SpaxerBoltEntity>of(SpaxerBoltEntity::new, MobCategory.MISC).sized(0.2F, 0.2F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build("spaxer_bolt"));

	private SpaxersEntities() {
	}
}
