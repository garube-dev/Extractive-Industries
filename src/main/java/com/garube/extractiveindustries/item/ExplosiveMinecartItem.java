package com.garube.extractiveindustries.item;

import com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType;
import com.garube.extractiveindustries.entity.ExplosiveMinecartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * Minecart item placing and dispensing {@link ExplosiveMinecartEntity} variants on rails.
 */
public class ExplosiveMinecartItem extends Item {
    private static final DispenseItemBehavior DISPENSE_ITEM_BEHAVIOR = new DefaultDispenseItemBehavior() {
        private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

        @Override
        public ItemStack execute(BlockSource source, ItemStack stack) {
            Direction direction = source.state().getValue(DispenserBlock.FACING);
            ServerLevel serverLevel = source.level();
            Vec3 center = source.center();
            double x = center.x() + (double) direction.getStepX() * 1.125;
            double y = Math.floor(center.y()) + (double) direction.getStepY();
            double z = center.z() + (double) direction.getStepZ() * 1.125;
            BlockPos targetPos = source.pos().relative(direction);
            BlockState targetState = serverLevel.getBlockState(targetPos);
            RailShape railShape = targetState.getBlock() instanceof BaseRailBlock railBlock
                    ? railBlock.getRailDirection(targetState, serverLevel, targetPos, null)
                    : RailShape.NORTH_SOUTH;
            double yOffset;
            if (targetState.is(BlockTags.RAILS)) {
                yOffset = railShape.isAscending() ? 0.6 : 0.1;
            } else {
                if (!targetState.isAir() || !serverLevel.getBlockState(targetPos.below()).is(BlockTags.RAILS)) {
                    return this.defaultDispenseItemBehavior.dispense(source, stack);
                }
                BlockState belowState = serverLevel.getBlockState(targetPos.below());
                RailShape belowRailShape = belowState.getBlock() instanceof BaseRailBlock railBlock
                        ? railBlock.getRailDirection(belowState, serverLevel, targetPos.below(), null)
                        : RailShape.NORTH_SOUTH;
                yOffset = direction != Direction.DOWN && belowRailShape.isAscending() ? -0.4 : -0.9;
            }

            ExplosiveType type = ((ExplosiveMinecartItem) stack.getItem()).explosiveType;
            ExplosiveMinecartEntity minecart = new ExplosiveMinecartEntity(serverLevel, x, y + yOffset, z, type);
            if (stack.has(DataComponents.CUSTOM_NAME)) {
                minecart.setCustomName(stack.getHoverName());
            }
            serverLevel.addFreshEntity(minecart);
            stack.shrink(1);
            return stack;
        }

        @Override
        protected void playSound(BlockSource source) {
            source.level().levelEvent(1000, source.pos(), 0);
        }
    };

    private final ExplosiveType explosiveType;

    public ExplosiveMinecartItem(ExplosiveType explosiveType, Properties properties) {
        super(properties);
        this.explosiveType = explosiveType;
        DispenserBlock.registerBehavior(this, DISPENSE_ITEM_BEHAVIOR);
    }

    public ExplosiveType getExplosiveType() {
        return explosiveType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.RAILS)) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerLevel serverLevel) {
            RailShape railShape = state.getBlock() instanceof BaseRailBlock railBlock
                    ? railBlock.getRailDirection(state, level, pos, null)
                    : RailShape.NORTH_SOUTH;
            double yOffset = railShape.isAscending() ? 0.5 : 0.0;
            ExplosiveMinecartEntity minecart = new ExplosiveMinecartEntity(
                    serverLevel,
                    pos.getX() + 0.5,
                    pos.getY() + 0.0625 + yOffset,
                    pos.getZ() + 0.5,
                    this.explosiveType
            );
            if (stack.has(DataComponents.CUSTOM_NAME)) {
                minecart.setCustomName(stack.getHoverName());
            }
            serverLevel.addFreshEntity(minecart);
            serverLevel.gameEvent(
                    GameEvent.ENTITY_PLACE,
                    pos,
                    GameEvent.Context.of(context.getPlayer(), serverLevel.getBlockState(pos.below()))
            );
        }
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
