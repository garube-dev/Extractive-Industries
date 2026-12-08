package com.garube.extractiveindustries.item;

import com.garube.extractiveindustries.compat.guideme.EiGuideCompat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Field manual item ("Resource Extraction and You") that opens the Extractive Industries GuideME book.
 */
public class GuidebookItem extends Item {
    public GuidebookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (!EiGuideCompat.openGuide(player)) {
                player.displayClientMessage(
                        Component.translatable("message.extractiveindustries.guidebook_requires_guideme")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(
                Component.translatable("tooltip.extractiveindustries.guidebook")
                        .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
    }
}
