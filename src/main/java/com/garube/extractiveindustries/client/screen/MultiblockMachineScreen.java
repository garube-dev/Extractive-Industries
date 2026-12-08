package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.menu.MultiblockMachineMenu;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.fml.ModList;

/**
 * Shared GUI screen for 3x3x3 multiblock machines (Coke Oven, Alloy Foundry, Blast Furnace, Kiln, Charcoal Furnace).
 */
public class MultiblockMachineScreen extends AbstractContainerScreen<MultiblockMachineMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 174;

    public static final int ARROW_X = 88;
    public static final int ARROW_Y = 44;
    public static final int ARROW_WIDTH = 26;
    public static final int ARROW_HEIGHT = 16;

    public MultiblockMachineScreen(MultiblockMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = 81;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Beveled panel background
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 2, y + imageHeight - 2, 0xFFFFFFFF);
        guiGraphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);

        // Slot backgrounds
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
            guiGraphics.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }

        // Burn indicator bar between input and fuel
        int flameX = x + 56;
        int flameY = y + 45;
        guiGraphics.fill(flameX, flameY, flameX + 14, flameY + 14, 0xFF373737);
        guiGraphics.fill(flameX + 1, flameY + 1, flameX + 13, flameY + 13, 0xFF1E1E1E);
        if (menu.getBurnTime() > 0) {
            int burnHeight = Math.max(1, (menu.getBurnTime() * 12) / menu.getBurnDuration());
            guiGraphics.fill(flameX + 1, flameY + 13 - burnHeight, flameX + 13, flameY + 13, 0xFFFF8C00);
        }

        // Clickable progress bar arrow (click opens recipes when JEI is present)
        int arrowX = x + ARROW_X;
        int arrowY = y + ARROW_Y;
        boolean hovered = isHovering(ARROW_X, ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, mouseX, mouseY);
        int borderColor = hovered ? 0xFFFFFFFF : 0xFF373737;
        guiGraphics.fill(arrowX, arrowY, arrowX + ARROW_WIDTH, arrowY + ARROW_HEIGHT, borderColor);
        guiGraphics.fill(arrowX + 1, arrowY + 1, arrowX + ARROW_WIDTH - 1, arrowY + ARROW_HEIGHT - 1, 0xFF1E1E1E);
        if (menu.getProgress() > 0) {
            int progWidth = Math.max(1, (menu.getProgress() * (ARROW_WIDTH - 2)) / menu.getMaxProgress());
            guiGraphics.fill(arrowX + 1, arrowY + 1, arrowX + 1 + progWidth, arrowY + ARROW_HEIGHT - 1, 0xFF4CAF50);
        }
        // Subtle arrow chevron inside the indicator bar
        int chevronColor = hovered ? 0xFFFFFFFF : 0x88CCCCCC;
        guiGraphics.fill(arrowX + 7, arrowY + 7, arrowX + 17, arrowY + 9, chevronColor);
        guiGraphics.fill(arrowX + 14, arrowY + 5, arrowX + 16, arrowY + 11, chevronColor);
        guiGraphics.fill(arrowX + 16, arrowY + 6, arrowX + 18, arrowY + 10, chevronColor);
        guiGraphics.fill(arrowX + 18, arrowY + 7, arrowX + 19, arrowY + 9, chevronColor);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, 6, 0x404040, false);

        MultiblockMachineType type = menu.getMachineType();
        Component status = menu.isFormed()
                ? Component.translatable("gui.extractiveindustries.multiblock_formed", type.dimensionsLabel())
                : Component.translatable("gui.extractiveindustries.multiblock_incomplete", type.dimensionsLabel(), type.casingBlock().getName());
        int color = menu.isFormed() ? 0x2E7D32 : 0xB71C1C;
        guiGraphics.drawString(font, status, 8, 16, color, false);

        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        if (!ModList.get().isLoaded("jei")
                && isHovering(ARROW_X, ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(
                    font,
                    java.util.List.of(Component.translatable(
                            "gui.extractiveindustries.multiblock_progress",
                            menu.getProgress(),
                            menu.getMaxProgress()
                    )),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }
}
