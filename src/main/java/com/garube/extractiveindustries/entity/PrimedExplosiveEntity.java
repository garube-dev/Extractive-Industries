package com.garube.extractiveindustries.entity;

import com.garube.extractiveindustries.block.ExplosiveBlock;
import com.garube.extractiveindustries.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PrimedExplosiveEntity extends PrimedTnt {
    private static final String TAG_EXPLOSION_RADIUS = "explosion_radius";
    private static final String TAG_DAMAGES_BLOCKS = "damages_blocks";
    private static final String TAG_DROP_BLOCKS = "drop_blocks";
    private static final String TAG_PIERCES_STONE = "pierces_stone";
    private static final String TAG_SETS_FIRE = "sets_fire";
    private static final String TAG_DAMAGES_ENTITIES = "damages_entities";
    private static final String TAG_SPHERICAL_BLAST = "spherical_blast";

    private @Nullable LivingEntity explosiveOwner;
    private float explosionRadius = 8.0F;
    private boolean damagesBlocks = true;
    private boolean dropBlocks = true;
    private boolean piercesStone = false;
    private boolean setsFire = false;
    private boolean damagesEntities = true;
    private boolean sphericalBlast = false;

    public PrimedExplosiveEntity(EntityType<? extends PrimedExplosiveEntity> entityType, Level level) {
        super(entityType, level);
    }

    public PrimedExplosiveEntity(
            Level level,
            double x,
            double y,
            double z,
            @Nullable LivingEntity owner,
            BlockState blockState,
            float explosionRadius,
            int fuseTicks,
            ExplosiveBlock.ExplosiveType type
    ) {
        this(ModEntities.PRIMED_EXPLOSIVE.get(), level);
        this.setPos(x, y, z);
        double angle = level.random.nextDouble() * (float) (Math.PI * 2);
        this.setDeltaMovement(-Math.sin(angle) * 0.02, 0.2F, -Math.cos(angle) * 0.02);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.explosiveOwner = owner;
        this.explosionRadius = explosionRadius;
        this.damagesBlocks = type.damagesBlocks();
        this.dropBlocks = type.dropsBlocks();
        this.piercesStone = type.piercesStone();
        this.setsFire = type.setsFire();
        this.damagesEntities = type.damagesEntities();
        this.sphericalBlast = type.sphericalBlast();
        this.setBlockState(blockState);
        this.setFuse(fuseTicks);
    }

    @Override
    protected void explode() {
        ExplosiveBlock.detonate(
                this.level(),
                this,
                null,
                this.getX(),
                this.getY(0.0625),
                this.getZ(),
                this.explosionRadius,
                this.damagesBlocks,
                this.dropBlocks,
                this.piercesStone,
                this.setsFire,
                this.damagesEntities,
                this.sphericalBlast
        );
    }

    @Override
    public @Nullable LivingEntity getOwner() {
        return this.explosiveOwner;
    }

    @Override
    public void restoreFrom(Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof PrimedExplosiveEntity other) {
            this.explosiveOwner = other.explosiveOwner;
            this.explosionRadius = other.explosionRadius;
            this.damagesBlocks = other.damagesBlocks;
            this.dropBlocks = other.dropBlocks;
            this.piercesStone = other.piercesStone;
            this.setsFire = other.setsFire;
            this.damagesEntities = other.damagesEntities;
            this.sphericalBlast = other.sphericalBlast;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat(TAG_EXPLOSION_RADIUS, this.explosionRadius);
        compound.putBoolean(TAG_DAMAGES_BLOCKS, this.damagesBlocks);
        compound.putBoolean(TAG_DROP_BLOCKS, this.dropBlocks);
        compound.putBoolean(TAG_PIERCES_STONE, this.piercesStone);
        compound.putBoolean(TAG_SETS_FIRE, this.setsFire);
        compound.putBoolean(TAG_DAMAGES_ENTITIES, this.damagesEntities);
        compound.putBoolean(TAG_SPHERICAL_BLAST, this.sphericalBlast);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains(TAG_EXPLOSION_RADIUS)) {
            this.explosionRadius = compound.getFloat(TAG_EXPLOSION_RADIUS);
        }
        if (compound.contains(TAG_DAMAGES_BLOCKS)) {
            this.damagesBlocks = compound.getBoolean(TAG_DAMAGES_BLOCKS);
        }
        if (compound.contains(TAG_DROP_BLOCKS)) {
            this.dropBlocks = compound.getBoolean(TAG_DROP_BLOCKS);
        }
        if (compound.contains(TAG_PIERCES_STONE)) {
            this.piercesStone = compound.getBoolean(TAG_PIERCES_STONE);
        }
        if (compound.contains(TAG_SETS_FIRE)) {
            this.setsFire = compound.getBoolean(TAG_SETS_FIRE);
        }
        if (compound.contains(TAG_DAMAGES_ENTITIES)) {
            this.damagesEntities = compound.getBoolean(TAG_DAMAGES_ENTITIES);
        }
        if (compound.contains(TAG_SPHERICAL_BLAST)) {
            this.sphericalBlast = compound.getBoolean(TAG_SPHERICAL_BLAST);
        }
    }
}
