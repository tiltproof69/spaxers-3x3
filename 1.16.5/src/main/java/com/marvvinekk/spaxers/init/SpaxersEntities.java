package com.marvvinekk.spaxers.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.RegistryObject;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

import com.marvvinekk.spaxers.area.WhirlwindEntity;
import com.marvvinekk.spaxers.area.SpaxerBoltEntity;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITIES, SpaxersMod.MODID);
	public static final RegistryObject<EntityType<WhirlwindEntity>> WHIRLWIND = REGISTRY.register("whirlwind",
			() -> EntityType.Builder.<WhirlwindEntity>create(WhirlwindEntity::new, EntityClassification.MISC).size(0.5F, 0.5F).disableSerialization().immuneToFire().trackingRange(8).func_233608_b_(Integer.MAX_VALUE).build("whirlwind"));
	public static final RegistryObject<EntityType<SpaxerBoltEntity>> BOLT = REGISTRY.register("spaxer_bolt",
			() -> EntityType.Builder.<SpaxerBoltEntity>create(SpaxerBoltEntity::new, EntityClassification.MISC).size(0.2F, 0.2F).disableSerialization().immuneToFire().trackingRange(8).func_233608_b_(Integer.MAX_VALUE).build("spaxer_bolt"));

	private SpaxersEntities() {
	}
}
