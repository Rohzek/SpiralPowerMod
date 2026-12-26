package com.rohzek.spiralpowermod.entity;

import com.rohzek.spiralpowermod.item.ModItems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

// Yoko's Rifle projectile. Original EntityBullet: no gravity, velocity factor
// 6.0, despawn after 60 ticks, default damage 10. The rifle computed mode
// damage (25 bullet / 15 spiral) but never actually passed it to the entity,
// so every shot did 10. The port passes the intended damage in.
public class BulletEntity extends ThrowableItemProjectile
{
	private static final EntityDataAccessor<Float> DAMAGE =
			SynchedEntityData.defineId(BulletEntity.class, EntityDataSerializers.FLOAT);

	public BulletEntity(EntityType<? extends BulletEntity> type, Level level)
	{
		super(type, level);
	}

	public BulletEntity(Level level, LivingEntity shooter, float damage)
	{
		super(ModEntities.BULLET.get(), shooter, level);
		this.entityData.set(DAMAGE, damage);
	}

	@Override
	protected Item getDefaultItem()
	{
		return ModItems.YOKO_BULLET.get();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder)
	{
		super.defineSynchedData(builder);
		builder.define(DAMAGE, 10.0F);
	}

	public float getDamage()
	{
		return this.entityData.get(DAMAGE);
	}

	// We don't want gravity effecting this.. it's a super OP bullet!
	@Override
	protected double getDefaultGravity()
	{
		return 0.0D;
	}

	@Override
	public void tick()
	{
		super.tick();
		// If 3 seconds has gone by without hitting anything, destroy it so it doesn't render forever
		if (this.tickCount > 60)
		{
			this.discard();
		}
	}

	// When this hits things.. We wanna do stuff yo!
	@Override
	protected void onHitEntity(EntityHitResult result)
	{
		super.onHitEntity(result);
		if (!this.level().isClientSide)
		{
			result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), getDamage());
			this.discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result)
	{
		super.onHitBlock(result);
		// The original only discarded on entity hit, so bullets flew through
		// blocks until the 60 tick timer ran out. Discarding on block hit is
		// a deliberate port fix, flagged in the PR.
		if (!this.level().isClientSide)
		{
			this.discard();
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag)
	{
		super.addAdditionalSaveData(tag);
		tag.putFloat("damage", getDamage());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag)
	{
		super.readAdditionalSaveData(tag);
		if (tag.contains("damage"))
		{
			this.entityData.set(DAMAGE, tag.getFloat("damage"));
		}
	}
}
