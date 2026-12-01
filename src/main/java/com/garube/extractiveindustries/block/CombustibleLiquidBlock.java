package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.fluid.CustomFluidType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link LiquidBlock} supporting flammability (burning liquids such as crude oils)
 * and explosive detonation on ignition (such as natural gas and hydrogen).
 */
public class CombustibleLiquidBlock extends LiquidBlock {
    private static final int MAX_CHAIN_DEPTH = 4;
    private static final int MAX_CLOUD_CLEAR = 256;
    private static final int MAX_DETONATIONS_PER_CLOUD = 8;
    private static final double MIN_DETONATION_SPACING_SQR = 9.0D;
    private static final int GAS_BURN_MIN_TICKS = 3;
    private static final int GAS_BURN_JITTER_TICKS = 3;
    private static final int GAS_SPREAD_MIN_TICKS = 2;
    private static final int GAS_SPREAD_JITTER_TICKS = 2;
    private static final ThreadLocal<Integer> CHAIN_DEPTH = ThreadLocal.withInitial(() -> 0);

    public record CombustionProperties(int flammability, int fireSpreadSpeed, float explosionRadius) {
        public boolean isFlammable() {
            return flammability > 0;
        }

        public boolean isExplosive() {
            return explosionRadius > 0.0F;
        }
    }

    private final CombustionProperties combustion;
    private final List<Supplier<MobEffectInstance>> insideEffects;
    private final float insideDamage;

    public CombustibleLiquidBlock(
            FlowingFluid fluid,
            Properties properties,
            CombustionProperties combustion
    ) {
        this(fluid, properties, combustion, List.of(), 0.0F);
    }

    public CombustibleLiquidBlock(
            FlowingFluid fluid,
            Properties properties,
            CombustionProperties combustion,
            List<Supplier<MobEffectInstance>> insideEffects
    ) {
        this(fluid, properties, combustion, insideEffects, 0.0F);
    }

    public CombustibleLiquidBlock(
            FlowingFluid fluid,
            Properties properties,
            CombustionProperties combustion,
            List<Supplier<MobEffectInstance>> insideEffects,
            float insideDamage
    ) {
        super(fluid, properties);
        this.combustion = combustion;
        this.insideEffects = List.copyOf(insideEffects);
        this.insideDamage = insideDamage;
    }

    public CombustionProperties getCombustion() {
        return combustion;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return combustion.flammability();
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return combustion.fireSpreadSpeed();
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return combustion.isFlammable();
    }

    @Override
    public void onCaughtFire(
            BlockState state,
            Level level,
            BlockPos pos,
            @Nullable Direction direction,
            @Nullable LivingEntity igniter
    ) {
        if (!level.isClientSide) {
            if (combustion.isExplosive()) {
                detonate(level, pos, igniter);
            } else if (combustion.isFlammable()) {
                igniteFlammable(level, pos, false);
            }
        }
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (!level.isClientSide && combustion.isExplosive()) {
            detonate(level, pos, explosion.getIndirectSourceEntity());
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && hasAdjacentIgnitionSource(level, pos)) {
            ignite(level, pos, null, false);
        }
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean isMoving
    ) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && hasAdjacentIgnitionSource(level, pos)) {
            ignite(level, pos, null, false);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide) {
            return;
        }
        if (entity instanceof LivingEntity living) {
            if (insideDamage > 0.0F) {
                living.hurt(level.damageSources().generic(), insideDamage);
            }
            if (!insideEffects.isEmpty()) {
                for (Supplier<MobEffectInstance> effectSupplier : insideEffects) {
                    MobEffectInstance effect = effectSupplier.get();
                    MobEffectInstance existing = living.getEffect(effect.getEffect());
                    if (existing == null || existing.getDuration() <= 50) {
                        living.addEffect(effect);
                    }
                }
            }
        }
        if (entity.isOnFire()) {
            LivingEntity igniter = entity instanceof LivingEntity living ? living : null;
            ignite(level, pos, igniter, false);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (!isFlammableGas()) {
            return;
        }

        // Propagate rapid combustion across contiguous gases before this gas block burns away.
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof CombustibleLiquidBlock combustible) {
                if (combustible.getCombustion().isExplosive()) {
                    combustible.detonate(level, neighborPos, null);
                } else if (combustible.isFlammableGas()) {
                    combustible.scheduleGasBurn(
                            level,
                            neighborPos,
                            GAS_SPREAD_MIN_TICKS + random.nextInt(GAS_SPREAD_JITTER_TICKS)
                    );
                    tryIgniteSurface(level, neighborPos);
                }
            }
        }

        level.sendParticles(
                ParticleTypes.FLAME,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                4,
                0.25D,
                0.25D,
                0.25D,
                0.02D
        );
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    /**
     * Ignites this fluid block: explosive gases detonate, flammable gases burn up rapidly,
     * and crude oils ignite on their surface.
     */
    public boolean ignite(Level level, BlockPos pos, @Nullable LivingEntity igniter, boolean replaceIfEnclosed) {
        if (level.isClientSide) {
            return combustion.isExplosive() || combustion.isFlammable();
        }
        if (combustion.isExplosive()) {
            detonate(level, pos, igniter);
            return true;
        }
        if (combustion.isFlammable()) {
            return igniteFlammable(level, pos, replaceIfEnclosed);
        }
        return false;
    }

    private boolean igniteFlammable(Level level, BlockPos pos, boolean replaceIfEnclosed) {
        if (isFlammableGas()) {
            scheduleGasBurn(level, pos, GAS_BURN_MIN_TICKS + level.getRandom().nextInt(GAS_BURN_JITTER_TICKS));
            tryIgniteSurface(level, pos);
            return true;
        }
        if (tryIgniteSurface(level, pos)) {
            if (combustion.flammability() >= 300) {
                for (Direction horizontal : Direction.Plane.HORIZONTAL) {
                    BlockPos neighborPos = pos.relative(horizontal);
                    if (level.getBlockState(neighborPos).getBlock() instanceof CombustibleLiquidBlock neighbor
                            && neighbor.getCombustion().isFlammable()
                            && !neighbor.isFlammableGas()) {
                        tryIgniteSurface(level, neighborPos);
                    }
                }
            }
            return true;
        }
        if (replaceIfEnclosed && !level.isRainingAt(pos)) {
            level.setBlock(pos, BaseFireBlock.getState(level, pos), 11);
            return true;
        }
        return false;
    }

    private boolean isFlammableGas() {
        return combustion.isFlammable()
                && !combustion.isExplosive()
                && fluid.getFluidType() instanceof CustomFluidType custom
                && custom.isGas();
    }

    private void scheduleGasBurn(Level level, BlockPos pos, int delayTicks) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, delayTicks);
        }
    }

    private void detonate(Level level, BlockPos origin, @Nullable LivingEntity igniter) {
        // Clear the entire contiguous explosive gas cloud up front so no source or flowing blocks survive or re-spread.
        List<DetonationSite> sites = clearContiguousExplosiveGas(level, origin, combustion.explosionRadius());

        int depth = CHAIN_DEPTH.get();
        if (depth >= MAX_CHAIN_DEPTH) {
            return;
        }

        CHAIN_DEPTH.set(depth + 1);
        try {
            for (DetonationSite site : sites) {
                level.explode(
                        igniter,
                        site.pos().getX() + 0.5,
                        site.pos().getY() + 0.5,
                        site.pos().getZ() + 0.5,
                        site.radius(),
                        true,
                        Level.ExplosionInteraction.TNT
                );
            }
        } finally {
            CHAIN_DEPTH.set(depth);
        }
    }

    private record DetonationSite(BlockPos pos, float radius) {
    }

    private List<DetonationSite> clearContiguousExplosiveGas(Level level, BlockPos origin, float originRadius) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        List<DetonationSite> sites = new ArrayList<>();

        BlockPos immutableOrigin = origin.immutable();
        visited.add(immutableOrigin);
        queue.add(immutableOrigin);
        if (level.getBlockState(immutableOrigin).getBlock() instanceof CombustibleLiquidBlock combustible
                && combustible.getCombustion().isExplosive()) {
            level.setBlock(immutableOrigin, Blocks.AIR.defaultBlockState(), 3);
        }
        sites.add(new DetonationSite(immutableOrigin, originRadius));

        while (!queue.isEmpty() && visited.size() < MAX_CLOUD_CLEAR) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                if (!visited.add(neighbor)) {
                    continue;
                }
                BlockState neighborState = level.getBlockState(neighbor);
                if (neighborState.getBlock() instanceof CombustibleLiquidBlock neighborGas
                        && neighborGas.getCombustion().isExplosive()) {
                    level.setBlock(neighbor, Blocks.AIR.defaultBlockState(), 3);
                    queue.add(neighbor);

                    if (sites.size() < MAX_DETONATIONS_PER_CLOUD && isFarFromExistingSites(neighbor, sites)) {
                        sites.add(new DetonationSite(neighbor, neighborGas.getCombustion().explosionRadius()));
                    }
                }
            }
        }

        return sites;
    }

    private static boolean isFarFromExistingSites(BlockPos candidate, List<DetonationSite> sites) {
        for (DetonationSite site : sites) {
            if (site.pos().distSqr(candidate) < MIN_DETONATION_SPACING_SQR) {
                return false;
            }
        }
        return true;
    }

    private static boolean tryIgniteSurface(Level level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        if (level.getBlockState(abovePos).isAir() && !level.isRainingAt(abovePos)) {
            level.setBlock(abovePos, BaseFireBlock.getState(level, abovePos), 11);
            return true;
        }
        return false;
    }

    private static boolean hasAdjacentIgnitionSource(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.is(BlockTags.FIRE) || neighborState.getFluidState().is(FluidTags.LAVA)) {
                return true;
            }
        }
        return false;
    }
}
