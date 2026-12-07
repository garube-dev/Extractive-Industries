package com.garube.extractiveindustries.entity;

import com.garube.extractiveindustries.block.ExplosiveBlock;
import com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModEntities;
import com.garube.extractiveindustries.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Minecart variant for any {@link ExplosiveType}, rendering the carried explosive block and
 * detonating with that explosive's blast, stone-piercing, fire, drop, and entity-damage rules.
 */
public class ExplosiveMinecartEntity extends MinecartTNT {
    private static final String TAG_EXPLOSIVE_TYPE = "explosive_type";
    private static final EntityDataAccessor<String> DATA_EXPLOSIVE_TYPE =
            SynchedEntityData.defineId(ExplosiveMinecartEntity.class, EntityDataSerializers.STRING);

    public ExplosiveMinecartEntity(EntityType<? extends ExplosiveMinecartEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ExplosiveMinecartEntity(Level level, double x, double y, double z, ExplosiveType explosiveType) {
        this(ModEntities.EXPLOSIVE_MINECART.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setExplosiveType(explosiveType);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EXPLOSIVE_TYPE, ExplosiveType.NITROGLYCERIN.id());
    }

    public ExplosiveType getExplosiveType() {
        return ExplosiveType.byId(this.entityData.get(DATA_EXPLOSIVE_TYPE));
    }

    public void setExplosiveType(ExplosiveType explosiveType) {
        this.entityData.set(DATA_EXPLOSIVE_TYPE, explosiveType.id());
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return ModBlocks.explosiveBlock(getExplosiveType()).get().defaultBlockState();
    }

    @Override
    protected Item getDropItem() {
        return ModItems.explosiveMinecart(getExplosiveType()).get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(this.getDropItem());
    }

    @Override
    public void activateMinecart(int x, int y, int z, boolean receivingPower) {
        if (receivingPower) {
            if (getExplosiveType().isInstant()) {
                this.explode(this.getDeltaMovement().horizontalDistanceSqr());
            } else if (this.getFuse() < 0) {
                this.primeFuse();
            }
        }
    }

    @Override
    protected void explode(@Nullable DamageSource damageSource, double radiusModifier) {
        if (!this.level().isClientSide) {
            ExplosiveType type = getExplosiveType();
            double speed = Math.min(Math.sqrt(radiusModifier), 5.0);
            float radius = (float) (type.radius() + this.random.nextDouble() * 1.5 * speed);
            ExplosiveBlock.detonate(
                    this.level(),
                    this,
                    damageSource,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    radius,
                    type
            );
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains(TAG_EXPLOSIVE_TYPE)) {
            this.setExplosiveType(ExplosiveType.byId(compound.getString(TAG_EXPLOSIVE_TYPE)));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString(TAG_EXPLOSIVE_TYPE, this.getExplosiveType().id());
    }
}
