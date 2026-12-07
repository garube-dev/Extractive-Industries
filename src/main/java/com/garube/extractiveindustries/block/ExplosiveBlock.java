package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.entity.PrimedExplosiveEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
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
        NITROGLYCERIN("nitroglycerin", "Nitroglycerin", 2.0F, DEFAULT_FUSE_TICKS, true, true, false, false, true, MapColor.COLOR_YELLOW),
        NUCLEAR_WEAPON("nuclear_weapon", "Nuclear Weapon", 5.0F, DEFAULT_FUSE_TICKS, true, true, true, true, true, MapColor.COLOR_GREEN),
        THERMONUCLEAR_WEAPON("thermonuclear_weapon", "Thermonuclear Weapon", 15.0F, DEFAULT_FUSE_TICKS, true, true, true, true, true, MapColor.COLOR_BLUE),
        DYNAMITE("dynamite", "Dynamite", 2.0F, 0, true, false, true, false, true, MapColor.COLOR_RED),
        MINING_NUKE("mining_nuke", "Mining Nuke", 5.0F, 0, true, false, true, false, true, MapColor.COLOR_LIGHT_GREEN),
        STUNT_EXPLOSIVE("stunt_explosive", "Stunt Explosive", 5.0F, 0, false, false, false, false, false, MapColor.COLOR_MAGENTA);

        private final String id;
        private final String englishName;
        private final float tntMultiplier;
        private final int fuseTicks;
        private final boolean damageBlocks;
        private final boolean dropBlocks;
        private final boolean pierceStone;
        private final boolean setFire;
        private final boolean damageEntities;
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
        detonate(level, source, null, x, y, z, radius, true, dropBlocks, false, false, true);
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
                type.damagesEntities()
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

        if (dropBlocks) {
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

        Explosion explosion = new Explosion(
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

        for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (serverPlayer.distanceToSqr(x, y, z) < 4096.0) {
                serverPlayer.connection.send(new ClientboundExplodePacket(
                        x,
                        y,
                        z,
                        radius,
                        explosion.getToBlow(),
                        explosion.getHitPlayers().get(serverPlayer),
                        explosion.getBlockInteraction(),
                        explosion.getSmallExplosionParticles(),
                        explosion.getLargeExplosionParticles(),
                        explosion.getExplosionSound()
                ));
            }
        }
    }
}
