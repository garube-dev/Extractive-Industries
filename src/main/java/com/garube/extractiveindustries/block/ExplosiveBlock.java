package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.entity.PrimedExplosiveEntity;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Custom explosive blocks with configurable TNT-relative blast radius, fuse time, block-drop,
 * stone-piercing, fire spread, and damage behavior.
 */
public class ExplosiveBlock extends Block {
    public static final float VANILLA_TNT_RADIUS = 4.0F;
    public static final int DEFAULT_FUSE_TICKS = 80;
    private static final float STONE_PIERCE_MAX_RESISTANCE = 12.0F;
    private static final float STONE_PIERCE_EFFECTIVE_RESISTANCE = 0.25F;

    public static final BooleanProperty UNSTABLE = BlockStateProperties.UNSTABLE;

    public static final MapCodec<ExplosiveBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.xmap(
                            ExplosiveType::byId,
                            ExplosiveType::id
                    ).fieldOf("explosive_type").forGetter(ExplosiveBlock::getExplosiveType),
                    propertiesCodec()
            ).apply(instance, ExplosiveBlock::new)
    );

    public enum ExplosiveType {
        NITROGLYCERIN("nitroglycerin", "Nitroglycerin", 2.0F, DEFAULT_FUSE_TICKS, true, true, false, false, true, false, MapColor.COLOR_YELLOW),
        NUCLEAR_WEAPON("nuclear_weapon", "Nuclear Weapon", 5.0F, DEFAULT_FUSE_TICKS, true, true, true, true, true, true, MapColor.COLOR_GREEN),
        ADVANCED_NUCLEAR_WEAPON("advanced_nuclear_weapon", "Advanced Nuclear Weapon", 7.5F, DEFAULT_FUSE_TICKS, true, true, true, true, true, true, MapColor.COLOR_CYAN),
        THERMONUCLEAR_WEAPON("thermonuclear_weapon", "Thermonuclear Weapon", 22.5F, DEFAULT_FUSE_TICKS, true, true, true, true, true, true, MapColor.COLOR_BLUE),
        DYNAMITE("dynamite", "Dynamite", 1.5F, 0, true, false, true, false, true, false, MapColor.COLOR_RED),
        MINING_NUKE("mining_nuke", "Mining Nuke", 3.0F, 0, true, false, true, false, true, false, MapColor.COLOR_LIGHT_GREEN),
        STUNT_EXPLOSIVE("stunt_explosive", "Stunt Explosive", 5.0F, 0, false, false, false, false, false, false, MapColor.COLOR_MAGENTA);

        private final String id;
        private final String englishName;
        private final float tntMultiplier;
        private final int fuseTicks;
        private final boolean damageBlocks;
        private final boolean dropBlocks;
        private final boolean pierceStone;
        private final boolean setFire;
        private final boolean damageEntities;
        private final boolean sphericalBlast;
        private final MapColor mapColor;

        ExplosiveType(
                String id,
                String englishName,
                float tntMultiplier,
                int fuseTicks,
                boolean damageBlocks,
                boolean dropBlocks,
                boolean pierceStone,
                boolean setFire,
                boolean damageEntities,
                boolean sphericalBlast,
                MapColor mapColor
        ) {
            this.id = id;
            this.englishName = englishName;
            this.tntMultiplier = tntMultiplier;
            this.fuseTicks = fuseTicks;
            this.damageBlocks = damageBlocks;
            this.dropBlocks = dropBlocks;
            this.pierceStone = pierceStone;
            this.setFire = setFire;
            this.damageEntities = damageEntities;
            this.sphericalBlast = sphericalBlast;
            this.mapColor = mapColor;
        }

        public static ExplosiveType byId(String id) {
            String normalized = id.toLowerCase(Locale.ROOT);
            for (ExplosiveType type : values()) {
                if (type.id.equals(normalized)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown explosive type: " + id);
        }

        public String id() {
            return id;
        }

        public String englishName() {
            return englishName;
        }

        public float tntMultiplier() {
            return tntMultiplier;
        }

        public float radius() {
            return VANILLA_TNT_RADIUS * tntMultiplier;
        }

        public int fuseTicks() {
            return fuseTicks;
        }

        public boolean isInstant() {
            return fuseTicks <= 0;
        }

        public boolean damagesBlocks() {
            return damageBlocks;
        }

        public boolean dropsBlocks() {
            return dropBlocks;
        }

        public boolean piercesStone() {
            return pierceStone;
        }

        public boolean setsFire() {
            return setFire;
        }

        public boolean damagesEntities() {
            return damageEntities;
        }

        public boolean sphericalBlast() {
            return sphericalBlast;
        }

        public MapColor mapColor() {
            return mapColor;
        }
    }

    private final ExplosiveType explosiveType;

    public ExplosiveBlock(ExplosiveType explosiveType, Properties properties) {
        super(properties);
        this.explosiveType = explosiveType;
        this.registerDefaultState(this.defaultBlockState().setValue(UNSTABLE, Boolean.FALSE));
    }

    public ExplosiveType getExplosiveType() {
        return explosiveType;
    }

    @Override
    public MapCodec<ExplosiveBlock> codec() {
        return CODEC;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 100;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 15;
    }

    @Override
    public void onCaughtFire(
            BlockState state,
            Level level,
            BlockPos pos,
            @Nullable Direction face,
            @Nullable LivingEntity igniter
    ) {
        if (!level.isClientSide) {
            if (explosiveType.isInstant()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                detonate(
                        level,
                        igniter,
                        null,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        explosiveType.radius(),
                        explosiveType
                );
            } else {
                PrimedExplosiveEntity primed = new PrimedExplosiveEntity(
                        level,
                        pos.getX() + 0.5,
                        pos.getY(),
                        pos.getZ() + 0.5,
                        igniter,
                        state,
                        explosiveType.radius(),
                        explosiveType.fuseTicks(),
                        explosiveType
                );
                level.addFreshEntity(primed);
                level.playSound(null, primed.getX(), primed.getY(), primed.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!oldState.is(state.getBlock()) && level.hasNeighborSignal(pos)) {
            onCaughtFire(state, level, pos, null, null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.hasNeighborSignal(pos)) {
            onCaughtFire(state, level, pos, null, null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !player.isCreative() && state.getValue(UNSTABLE)) {
            onCaughtFire(state, level, pos, null, null);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (!level.isClientSide) {
            int fuse = explosiveType.isInstant()
                    ? 1
                    : level.random.nextInt(explosiveType.fuseTicks() / 4) + explosiveType.fuseTicks() / 8;
            PrimedExplosiveEntity primed = new PrimedExplosiveEntity(
                    level,
                    pos.getX() + 0.5,
                    pos.getY(),
                    pos.getZ() + 0.5,
                    explosion.getIndirectSourceEntity(),
                    this.defaultBlockState(),
                    explosiveType.radius(),
                    fuse,
                    explosiveType
            );
            level.addFreshEntity(primed);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        onCaughtFire(state, level, pos, hitResult.getDirection(), player);
        if (!level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        }
        Item item = stack.getItem();
        if (stack.is(Items.FLINT_AND_STEEL)) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        } else {
            stack.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(item));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide) {
            BlockPos blockPos = hit.getBlockPos();
            Entity owner = projectile.getOwner();
            if (projectile.isOnFire() && projectile.mayInteract(level, blockPos)) {
                onCaughtFire(state, level, blockPos, null, owner instanceof LivingEntity living ? living : null);
                if (!level.getBlockState(blockPos).isAir()) {
                    level.removeBlock(blockPos, false);
                }
            }
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UNSTABLE);
    }

    public static void detonate(
            Level level,
            @Nullable Entity source,
            double x,
            double y,
            double z,
            float radius,
            boolean dropBlocks
    ) {
        detonate(level, source, null, x, y, z, radius, true, dropBlocks, false, false, true, false);
    }

    public static void detonate(
            Level level,
            @Nullable Entity source,
            @Nullable DamageSource damageSource,
            double x,
            double y,
            double z,
            float radius,
            ExplosiveType type
    ) {
        detonate(
                level,
                source,
                damageSource,
                x,
                y,
                z,
                radius,
                type.damagesBlocks(),
                type.dropsBlocks(),
                type.piercesStone(),
                type.setsFire(),
                type.damagesEntities(),
                type.sphericalBlast()
        );
    }

    public static void detonate(
            Level level,
            @Nullable Entity source,
            @Nullable DamageSource damageSource,
            double x,
            double y,
            double z,
            float radius,
            boolean damagesBlocks,
            boolean dropBlocks,
            boolean piercesStone,
            boolean setsFire,
            boolean damagesEntities
    ) {
        detonate(
                level,
                source,
                damageSource,
                x,
                y,
                z,
                radius,
                damagesBlocks,
                dropBlocks,
                piercesStone,
                setsFire,
                damagesEntities,
                false
        );
    }

    public static void detonate(
            Level level,
            @Nullable Entity source,
            @Nullable DamageSource damageSource,
            double x,
            double y,
            double z,
            float radius,
            boolean damagesBlocks,
            boolean dropBlocks,
            boolean piercesStone,
            boolean setsFire,
            boolean damagesEntities,
            boolean sphericalBlast
    ) {
        DamageSource effectiveDamageSource = damageSource != null
                ? damageSource
                : Explosion.getDefaultDamageSource(level, source);

        ExplosionDamageCalculator damageCalculator = new ExplosionDamageCalculator() {
            @Override
            public Optional<Float> getBlockExplosionResistance(
                    Explosion explosion,
                    BlockGetter getter,
                    BlockPos pos,
                    BlockState state,
                    FluidState fluid
            ) {
                Optional<Float> base = super.getBlockExplosionResistance(explosion, getter, pos, state, fluid);
                if (source != null) {
                    base = base.map(res -> source.getBlockExplosionResistance(explosion, getter, pos, state, fluid, res));
                }
                if (piercesStone
                        && base.isPresent()
                        && state.getDestroySpeed(getter, pos) >= 0.0F
                        && base.get() <= STONE_PIERCE_MAX_RESISTANCE) {
                    return Optional.of(Math.min(base.get(), STONE_PIERCE_EFFECTIVE_RESISTANCE));
                }
                return base;
            }

            @Override
            public boolean shouldBlockExplode(
                    Explosion explosion,
                    BlockGetter getter,
                    BlockPos pos,
                    BlockState state,
                    float power
            ) {
                if (!damagesBlocks) {
                    return false;
                }
                return source == null || source.shouldBlockExplode(explosion, getter, pos, state, power);
            }

            @Override
            public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
                return damagesEntities;
            }
        };

        if (!damagesBlocks) {
            level.explode(
                    source,
                    effectiveDamageSource,
                    damageCalculator,
                    x,
                    y,
                    z,
                    radius,
                    false,
                    Level.ExplosionInteraction.NONE,
                    ParticleTypes.EXPLOSION_EMITTER,
                    ParticleTypes.EXPLOSION_EMITTER,
                    SoundEvents.GENERIC_EXPLODE
            );
            return;
        }

        if (dropBlocks && !sphericalBlast) {
            level.explode(
                    source,
                    effectiveDamageSource,
                    damageCalculator,
                    x,
                    y,
                    z,
                    radius,
                    setsFire,
                    Level.ExplosionInteraction.TNT
            );
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Explosion explosion = sphericalBlast
                ? new SphericalExplosion(
                        serverLevel,
                        source,
                        effectiveDamageSource,
                        damageCalculator,
                        x,
                        y,
                        z,
                        radius,
                        setsFire,
                        dropBlocks
                )
                : new Explosion(
                        serverLevel,
                        source,
                        effectiveDamageSource,
                        damageCalculator,
                        x,
                        y,
                        z,
                        radius,
                        setsFire,
                        Explosion.BlockInteraction.DESTROY,
                        ParticleTypes.EXPLOSION,
                        ParticleTypes.EXPLOSION_EMITTER,
                        SoundEvents.GENERIC_EXPLODE
                ) {
                    @Override
                    public void finalizeExplosion(boolean spawnParticles) {
                        for (BlockPos blockPos : this.getToBlow()) {
                            BlockState blockState = serverLevel.getBlockState(blockPos);
                            if (!blockState.isAir()) {
                                blockState.onBlockExploded(serverLevel, blockPos, this);
                            }
                        }
                        if (setsFire) {
                            for (BlockPos blockPos : this.getToBlow()) {
                                if (serverLevel.random.nextInt(3) == 0
                                        && serverLevel.getBlockState(blockPos).isAir()
                                        && serverLevel.getBlockState(blockPos.below()).isSolidRender(serverLevel, blockPos.below())) {
                                    serverLevel.setBlockAndUpdate(blockPos, BaseFireBlock.getState(serverLevel, blockPos));
                                }
                            }
                        }
                    }
                };

        if (EventHooks.onExplosionStart(serverLevel, explosion)) {
            return;
        }

        explosion.explode();
        explosion.finalizeExplosion(false);

        List<BlockPos> packetBlocks = (explosion.getToBlow().size() > 16384 || radius > 90.0F)
                ? List.of()
                : explosion.getToBlow();
        double notifyRange = Math.max(64.0, (double) radius * 2.0 + 16.0);
        double notifyRangeSq = notifyRange * notifyRange;

        for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (serverPlayer.distanceToSqr(x, y, z) < notifyRangeSq) {
                serverPlayer.connection.send(new ClientboundExplodePacket(
                        x,
                        y,
                        z,
                        radius,
                        packetBlocks,
                        explosion.getHitPlayers().get(serverPlayer),
                        explosion.getBlockInteraction(),
                        explosion.getSmallExplosionParticles(),
                        explosion.getLargeExplosionParticles(),
                        explosion.getExplosionSound()
                ));
            }
        }
    }

    /**
     * Explosion using 3D octant radial power propagation for isotropic spherical blast patterns
     * at large nuclear/thermonuclear radii while preserving resistance shadowing and entity physics.
     */
    private static final class SphericalExplosion extends Explosion {
        private static final int[] OCTANT_SIGNS = {1, -1};
        private static final int FAST_FINALIZE_THRESHOLD = 32768;

        private final ServerLevel serverLevel;
        private final @Nullable Entity sourceEntity;
        private final DamageSource blastDamageSource;
        private final ExplosionDamageCalculator blastDamageCalculator;
        private final double centerX;
        private final double centerY;
        private final double centerZ;
        private final float blastRadius;
        private final boolean setsFire;
        private final boolean dropBlocks;
        private final BitSet rimBits = new BitSet();

        SphericalExplosion(
                ServerLevel serverLevel,
                @Nullable Entity sourceEntity,
                DamageSource damageSource,
                ExplosionDamageCalculator damageCalculator,
                double x,
                double y,
                double z,
                float radius,
                boolean setsFire,
                boolean dropBlocks
        ) {
            super(
                    serverLevel,
                    sourceEntity,
                    damageSource,
                    damageCalculator,
                    x,
                    y,
                    z,
                    radius,
                    setsFire,
                    dropBlocks ? BlockInteraction.DESTROY_WITH_DECAY : BlockInteraction.DESTROY,
                    ParticleTypes.EXPLOSION,
                    ParticleTypes.EXPLOSION_EMITTER,
                    SoundEvents.GENERIC_EXPLODE
            );
            this.serverLevel = serverLevel;
            this.sourceEntity = sourceEntity;
            this.blastDamageSource = damageSource;
            this.blastDamageCalculator = damageCalculator;
            this.centerX = x;
            this.centerY = y;
            this.centerZ = z;
            this.blastRadius = radius;
            this.setsFire = setsFire;
            this.dropBlocks = dropBlocks;
        }

        @Override
        public void explode() {
            this.serverLevel.gameEvent(this.sourceEntity, GameEvent.EXPLODE, new Vec3(this.centerX, this.centerY, this.centerZ));

            int maxGrid = Math.max(1, Mth.ceil(this.blastRadius / 0.75F) + 2);
            int maxDistSq = maxGrid * maxGrid;
            int stride = maxGrid + 1;
            int stride2 = stride * stride;

            float[] sqrtTable = new float[3 * maxDistSq + 1];
            for (int i = 0; i < sqrtTable.length; i++) {
                sqrtTable[i] = (float) Math.sqrt(i);
            }
            float[] powerGrid = new float[stride * stride2];

            int cx = Mth.floor(this.centerX);
            int cy = Mth.floor(this.centerY);
            int cz = Mth.floor(this.centerZ);
            int minBuildY = this.serverLevel.getMinBuildHeight();
            int maxBuildY = this.serverLevel.getMaxBuildHeight() - 1;

            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();
            List<BlockPos> blown = this.getToBlow();

            for (int sx : OCTANT_SIGNS) {
                for (int sy : OCTANT_SIGNS) {
                    for (int sz : OCTANT_SIGNS) {
                        Arrays.fill(powerGrid, 0.0F);
                        for (int ix = 0; ix <= maxGrid; ix++) {
                            int wx = cx + sx * ix;
                            int ix2 = ix * ix;
                            int xBase = ix * stride2;
                            for (int iy = 0; iy <= maxGrid; iy++) {
                                int ixy2 = ix2 + iy * iy;
                                if (ixy2 > maxDistSq) {
                                    break;
                                }
                                int wy = cy + sy * iy;
                                if (wy < minBuildY || wy > maxBuildY) {
                                    continue;
                                }
                                int xyBase = xBase + iy * stride;
                                for (int iz = 0; iz <= maxGrid; iz++) {
                                    int i2 = ixy2 + iz * iz;
                                    if (i2 > maxDistSq) {
                                        break;
                                    }
                                    int idx = xyBase + iz;
                                    float powerBeforeBlock;
                                    float stepLen;
                                    if (ix == 0 && iy == 0 && iz == 0) {
                                        powerBeforeBlock = this.blastRadius;
                                        stepLen = 1.0F;
                                    } else {
                                        float pX = ix > 0 ? powerGrid[idx - stride2] : 0.0F;
                                        float pY = iy > 0 ? powerGrid[idx - stride] : 0.0F;
                                        float pZ = iz > 0 ? powerGrid[idx - 1] : 0.0F;
                                        if (pX <= 0.0F && pY <= 0.0F && pZ <= 0.0F) {
                                            continue;
                                        }
                                        int sum = ix + iy + iz;
                                        float invSum = 1.0F / sum;
                                        float wX = ix * invSum;
                                        float wY = iy * invSum;
                                        float wZ = iz * invSum;
                                        float incomingPower = wX * pX + wY * pY + wZ * pZ;

                                        float curDist = sqrtTable[i2];
                                        float prevDistAvg =
                                                (ix > 0 ? wX * sqrtTable[i2 - 2 * ix + 1] : 0.0F)
                                                + (iy > 0 ? wY * sqrtTable[i2 - 2 * iy + 1] : 0.0F)
                                                + (iz > 0 ? wZ * sqrtTable[i2 - 2 * iz + 1] : 0.0F);
                                        stepLen = Math.max(0.05F, curDist - prevDistAvg);
                                        powerBeforeBlock = incomingPower - 0.75F * stepLen;
                                        if (powerBeforeBlock <= 0.0F) {
                                            continue;
                                        }
                                    }

                                    int wz = cz + sz * iz;
                                    mutablePos.set(wx, wy, wz);
                                    BlockState blockState = this.serverLevel.getBlockState(mutablePos);
                                    FluidState fluidState = blockState.getFluidState();

                                    float afterBlock = powerBeforeBlock;
                                    if (!blockState.isAir() || !fluidState.isEmpty()) {
                                        Optional<Float> resistance = this.blastDamageCalculator.getBlockExplosionResistance(
                                                this, this.serverLevel, mutablePos, blockState, fluidState
                                        );
                                        if (resistance.isPresent()) {
                                            afterBlock -= (resistance.get() + 0.3F) * stepLen;
                                        }
                                    }

                                    if (afterBlock <= 0.0F) {
                                        continue;
                                    }
                                    powerGrid[idx] = afterBlock;

                                    boolean emit = (sx == 1 || ix > 0) && (sy == 1 || iy > 0) && (sz == 1 || iz > 0);
                                    if (!emit) {
                                        continue;
                                    }

                                    if (!blockState.isAir()) {
                                        float edgeThreshold = this.serverLevel.random.nextFloat() * 0.06F * this.blastRadius;
                                        if (afterBlock > edgeThreshold
                                                && this.blastDamageCalculator.shouldBlockExplode(
                                                        this, this.serverLevel, mutablePos, blockState, afterBlock
                                                )) {
                                            int blowIndex = blown.size();
                                            blown.add(mutablePos.immutable());
                                            if (afterBlock < 2.5F) {
                                                this.rimBits.set(blowIndex);
                                            }
                                        }
                                    } else if (this.setsFire && wy > minBuildY) {
                                        belowPos.set(wx, wy - 1, wz);
                                        if (!this.serverLevel.getBlockState(belowPos).isAir()
                                                && this.blastDamageCalculator.shouldBlockExplode(
                                                        this, this.serverLevel, mutablePos, blockState, afterBlock
                                                )) {
                                            int blowIndex = blown.size();
                                            blown.add(mutablePos.immutable());
                                            this.rimBits.set(blowIndex);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            float doubleRadius = this.blastRadius * 2.0F;
            int minX = Mth.floor(this.centerX - (double) doubleRadius - 1.0);
            int maxX = Mth.floor(this.centerX + (double) doubleRadius + 1.0);
            int minY = Mth.floor(this.centerY - (double) doubleRadius - 1.0);
            int maxY = Mth.floor(this.centerY + (double) doubleRadius + 1.0);
            int minZ = Mth.floor(this.centerZ - (double) doubleRadius - 1.0);
            int maxZ = Mth.floor(this.centerZ + (double) doubleRadius + 1.0);
            List<Entity> entities = this.serverLevel.getEntities(
                    this.sourceEntity,
                    new AABB(minX, minY, minZ, maxX, maxY, maxZ)
            );
            EventHooks.onExplosionDetonate(this.serverLevel, this, entities, doubleRadius);
            Vec3 centerVec = new Vec3(this.centerX, this.centerY, this.centerZ);

            for (Entity entity : entities) {
                if (entity.ignoreExplosion(this)) {
                    continue;
                }
                double normalizedDist = Math.sqrt(entity.distanceToSqr(centerVec)) / (double) doubleRadius;
                if (normalizedDist <= 1.0) {
                    double dx = entity.getX() - this.centerX;
                    double dy = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.centerY;
                    double dz = entity.getZ() - this.centerZ;
                    double dirLen = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dirLen != 0.0) {
                        dx /= dirLen;
                        dy /= dirLen;
                        dz /= dirLen;
                        if (this.blastDamageCalculator.shouldDamageEntity(this, entity)) {
                            entity.hurt(
                                    this.blastDamageSource,
                                    this.blastDamageCalculator.getEntityDamageAmount(this, entity)
                            );
                        }
                        double seen = (1.0 - normalizedDist)
                                * (double) getSeenPercent(centerVec, entity)
                                * (double) this.blastDamageCalculator.getKnockbackMultiplier(entity);
                        double knockback;
                        if (entity instanceof LivingEntity living) {
                            knockback = seen * (1.0 - living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
                        } else {
                            knockback = seen;
                        }
                        Vec3 velocity = EventHooks.getExplosionKnockback(
                                this.serverLevel,
                                this,
                                entity,
                                new Vec3(dx * knockback, dy * knockback, dz * knockback)
                        );
                        entity.setDeltaMovement(entity.getDeltaMovement().add(velocity));
                        if (entity instanceof Player player
                                && !player.isSpectator()
                                && (!player.isCreative() || !player.getAbilities().flying)) {
                            this.getHitPlayers().put(player, velocity);
                        }
                        entity.onExplosionHit(this.sourceEntity);
                    }
                }
            }
        }

        @Override
        public void finalizeExplosion(boolean spawnParticles) {
            if (!this.interactsWithBlocks()) {
                return;
            }
            List<BlockPos> blown = this.getToBlow();
            if (this.dropBlocks && blown.size() <= FAST_FINALIZE_THRESHOLD) {
                super.finalizeExplosion(false);
                return;
            }

            if (!this.dropBlocks && blown.size() <= FAST_FINALIZE_THRESHOLD) {
                Util.shuffle(blown, this.serverLevel.random);
                for (BlockPos blockPos : blown) {
                    BlockState blockState = this.serverLevel.getBlockState(blockPos);
                    if (!blockState.isAir()) {
                        blockState.onBlockExploded(this.serverLevel, blockPos, this);
                    }
                }
                if (this.setsFire) {
                    placeFire(blown);
                }
                return;
            }

            Map<Item, List<Pair<ItemStack, BlockPos>>> dropBuckets = this.dropBlocks ? new HashMap<>() : null;
            for (int i = 0; i < blown.size(); i++) {
                BlockPos pos = blown.get(i);
                BlockState state = this.serverLevel.getBlockState(pos);
                if (state.isAir()) {
                    continue;
                }
                if (this.dropBlocks && state.canDropFromExplosion(this.serverLevel, pos, this)) {
                    LootParams.Builder lootBuilder = new LootParams.Builder(this.serverLevel)
                            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                            .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                            .withOptionalParameter(
                                    LootContextParams.BLOCK_ENTITY,
                                    state.hasBlockEntity() ? this.serverLevel.getBlockEntity(pos) : null
                            )
                            .withOptionalParameter(LootContextParams.THIS_ENTITY, this.sourceEntity)
                            .withParameter(LootContextParams.EXPLOSION_RADIUS, this.blastRadius);
                    for (ItemStack drop : state.getDrops(lootBuilder)) {
                        addMergedDrop(dropBuckets, drop, pos);
                    }
                }
                boolean complexOrRim = this.rimBits.get(i)
                        || state.hasBlockEntity()
                        || state.getBlock() instanceof TntBlock
                        || state.getBlock() instanceof ExplosiveBlock;
                if (complexOrRim) {
                    state.onBlockExploded(this.serverLevel, pos, this);
                } else {
                    this.serverLevel.setBlock(
                            pos,
                            Blocks.AIR.defaultBlockState(),
                            Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE
                    );
                }
            }

            if (dropBuckets != null) {
                for (List<Pair<ItemStack, BlockPos>> bucket : dropBuckets.values()) {
                    for (Pair<ItemStack, BlockPos> pair : bucket) {
                        Block.popResource(this.serverLevel, pair.getSecond(), pair.getFirst());
                    }
                }
            }

            if (this.setsFire) {
                placeFire(blown);
            }
        }

        private void placeFire(List<BlockPos> blown) {
            for (BlockPos blockPos : blown) {
                if (this.serverLevel.random.nextInt(3) == 0
                        && this.serverLevel.getBlockState(blockPos).isAir()
                        && this.serverLevel.getBlockState(blockPos.below()).isSolidRender(this.serverLevel, blockPos.below())) {
                    this.serverLevel.setBlockAndUpdate(blockPos, BaseFireBlock.getState(this.serverLevel, blockPos));
                }
            }
        }

        private static void addMergedDrop(
                Map<Item, List<Pair<ItemStack, BlockPos>>> dropBuckets,
                ItemStack stack,
                BlockPos pos
        ) {
            if (stack.isEmpty()) {
                return;
            }
            List<Pair<ItemStack, BlockPos>> bucket = dropBuckets.computeIfAbsent(stack.getItem(), ignored -> new ArrayList<>());
            for (int i = bucket.size() - 1; i >= 0; i--) {
                ItemStack existing = bucket.get(i).getFirst();
                if (ItemStack.isSameItemSameComponents(existing, stack)) {
                    int maxStack = existing.getMaxStackSize();
                    if (existing.getCount() < maxStack) {
                        int transferable = Math.min(stack.getCount(), maxStack - existing.getCount());
                        existing.grow(transferable);
                        stack.shrink(transferable);
                        if (stack.isEmpty()) {
                            return;
                        }
                    }
                }
            }
            if (!stack.isEmpty()) {
                bucket.add(Pair.of(stack, pos));
            }
        }
    }
}
