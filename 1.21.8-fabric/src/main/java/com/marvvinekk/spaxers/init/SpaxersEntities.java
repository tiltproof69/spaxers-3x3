package com.marvvinekk.spaxers.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

import com.marvvinekk.spaxers.area.WhirlwindEntity;
import com.marvvinekk.spaxers.area.SpaxerBoltEntity;
import com.marvvinekk.spaxers.SpaxersMod;

public final class SpaxersEntities {
	public static final Supplier<EntityType<WhirlwindEntity>> WHIRLWIND = register(BuiltInRegistries.ENTITY_TYPE, "whirlwind",
			() -> EntityType.Builder.<WhirlwindEntity>of(WhirlwindEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, "whirlwind"))));
	public static final Supplier<EntityType<SpaxerBoltEntity>> BOLT = register(BuiltInRegistries.ENTITY_TYPE, "spaxer_bolt",
			() -> EntityType.Builder.<SpaxerBoltEntity>of(SpaxerBoltEntity::new, MobCategory.MISC).sized(0.2F, 0.2F).noSave().fireImmune().clientTrackingRange(8).updateInterval(Integer.MAX_VALUE).build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, "spaxer_bolt"))));

	private SpaxersEntities() {
	}

	public static void register() {
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, ResourceLocation.fromNamespaceAndPath(SpaxersMod.MODID, name), factory.get());
		return () -> value;
	}
}
