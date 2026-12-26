package com.rohzek.spiralpowermod.entity;

import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEntities
{
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
			DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, RefStrings.MODID);

	// Original: EntityRegistry.registerModEntity(EntityBullet.class, "BULLET", 0, mod, 64, 10, true)
	// tracking range 64, update frequency 10, velocity updates on.
	public static final Supplier<EntityType<BulletEntity>> BULLET = ENTITY_TYPES.register("bullet",
			() -> EntityType.Builder.<BulletEntity>of(BulletEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(64)
					.updateInterval(10)
					.build("bullet"));
}
