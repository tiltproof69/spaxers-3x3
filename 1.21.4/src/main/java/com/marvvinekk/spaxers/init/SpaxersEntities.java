package com.marvvinekk.spaxers.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.area.WhirlwindEntity;
import com.marvvinekk.spaxers.area.SpaxerBoltEntity;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, SpaxersMod.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<WhirlwindEntity>> WHIRLWIND = REGISTRY.register("whirlwind",
			() -> EntityType.Builder.<WhirlwindEntity>of(WhirlwindEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, "whirlwind"))));
	public static final DeferredHolder<EntityType<?>, EntityType<SpaxerBoltEntity>> BOLT = REGISTRY.register("spaxer_bolt",
			() -> EntityType.Builder.<SpaxerBoltEntity>of(SpaxerBoltEntity::new, MobCategory.MISC).sized(0.2F, 0.2F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, "spaxer_bolt"))));

	private SpaxersEntities() {
	}
}
