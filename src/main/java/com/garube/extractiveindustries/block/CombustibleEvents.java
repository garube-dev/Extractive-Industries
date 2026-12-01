package com.garube.extractiveindustries.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Allows igniting combustible oils and explosive gases directly when a player uses
 * flint and steel or a fire charge against a block adjacent to or submerged in the fluid.
 */
public final class CombustibleEvents {
    private CombustibleEvents() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getFace() == null) {
            return;
        }

        ItemStack stack = event.getItemStack();
        boolean isFlint = stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT);
        boolean isFireCharge = stack.is(Items.FIRE_CHARGE);
        if (!isFlint && !isFireCharge) {
            return;
        }

        Level level = event.getLevel();
        BlockPos targetPos = event.getPos().relative(event.getFace());
        BlockState targetState = level.getBlockState(targetPos);
        if (!(targetState.getBlock() instanceof CombustibleLiquidBlock combustible)) {
            return;
        }

        Player player = event.getEntity();
        if (!level.isClientSide && !combustible.ignite(level, targetPos, player, true)) {
            return;
        }

        level.playSound(
                player,
                targetPos,
                isFireCharge ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE,
                SoundSource.BLOCKS,
                1.0F,
                level.getRandom().nextFloat() * 0.4F + 0.8F
        );
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, targetPos);

        if (!level.isClientSide && player != null && !player.hasInfiniteMaterials()) {
            if (isFlint) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            } else {
                stack.shrink(1);
            }
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
    }
}
