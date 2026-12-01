package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.network.UpdateMachineConfigPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Client-side base screen for Extractive Industries machines, providing classic beveled panel
 * rendering, a left-hand EU energy buffer gauge with tooltip, numeric input boxes, and sync helpers.
 */
public abstract class MachineScreen<T extends MachineMenu> extends AbstractContainerScreen<T> {
    protected static final int PANEL_WIDTH = 216;
    protected static final int PANEL_HEIGHT = 132;

    protected static final int EU_BAR_X = 12;
    protected static final int EU_BAR_Y = 22;
    protected static final int EU_BAR_WIDTH = 16;
    protected static final int EU_BAR_HEIGHT = 82;

    protected static final int TEXT_DARK = 0x404040;
    protected static final int TEXT_MUTED = 0x606060;

    protected MachineScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
    }

    protected EditBox createNumericBox(int relX, int relY, int width, int initialValue, int maxLength) {
        EditBox box = new EditBox(
                this.font,
                leftPos + relX,
                topPos + relY,
                width,
                16,
                Component.empty()
        );
        box.setMaxLength(maxLength);
        box.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        box.setValue(Integer.toString(initialValue));
        addRenderableWidget(box);
        return box;
    }

    protected Button createApplyButton(int relX, int relY, int width, Runnable onApply) {
        Button button = Button.builder(
                        Component.translatable("gui.extractiveindustries.apply"),
                        btn -> onApply.run()
                )
                .bounds(leftPos + relX, topPos + relY, width, 18)
                .build();
        addRenderableWidget(button);
        return button;
    }

    protected void renderVerticalBar(
            GuiGraphics guiGraphics,
            int relX,
            int relY,
            int width,
            int height,
            int current,
            int max,
            int topColor,
            int bottomColor
    ) {
        int x = leftPos + relX;
        int y = topPos + relY;

        // Recessed Minecraft slot-style border
        guiGraphics.fill(x, y, x + width, y + height, 0xFF373737);
        guiGraphics.fill(x + 1, y + 1, x + width, y + height, 0xFFFFFFFF);
        guiGraphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF1A1A1A);

        int innerWidth = width - 2;
        int innerHeight = height - 2;
        if (current > 0 && max > 0) {
            int filledHeight = Mth.clamp(Math.round((current / (float) max) * innerHeight), 1, innerHeight);
            int fillTop = y + height - 1 - filledHeight;
            guiGraphics.fillGradient(
                    x + 1,
                    fillTop,
                    x + 1 + innerWidth,
                    y + height - 1,
                    topColor,
                    bottomColor
            );
        }

        // Subtle quarter tick markers for readability
        for (int q = 1; q <= 3; q++) {
            int tickY = y + 1 + (innerHeight * q) / 4;
            guiGraphics.fill(x + 1, tickY, x + 4, tickY + 1, 0x66000000);
        }
    }

    protected void drawPanelBackground(GuiGraphics guiGraphics) {
        int x = leftPos;
        int y = topPos;
        int w = imageWidth;
        int h = imageHeight;

        guiGraphics.fill(x, y, x + w, y + h, 0xFF000000);
        guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF555555);
        guiGraphics.fill(x + 1, y + 1, x + w - 2, y + h - 2, 0xFFFFFFFF);
        guiGraphics.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6);
    }

    protected void renderEuGauge(GuiGraphics guiGraphics, int euStored, int maxEu) {
        int percent = Math.round(Mth.clamp(euStored / (float) Math.max(1, maxEu), 0.0F, 1.0F) * 100.0F);
        guiGraphics.drawCenteredString(this.font, Component.translatable("gui.extractiveindustries.eu_short"),
                leftPos + EU_BAR_X + EU_BAR_WIDTH / 2, topPos + 10, TEXT_DARK);
        renderVerticalBar(
                guiGraphics,
                EU_BAR_X,
                EU_BAR_Y,
                EU_BAR_WIDTH,
                EU_BAR_HEIGHT,
                euStored,
                maxEu,
                0xFF7BE842,
                0xFF219638
        );
        guiGraphics.drawString(
                this.font,
                percent + "%",
                leftPos + EU_BAR_X + Math.max(0, (EU_BAR_WIDTH - this.font.width(percent + "%")) / 2),
                topPos + EU_BAR_Y + EU_BAR_HEIGHT + 4,
                TEXT_DARK,
                false
        );
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        drawPanelBackground(guiGraphics);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Rendered explicitly per screen without vanilla player-inventory label
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderExtraTooltips(guiGraphics, mouseX, mouseY);
    }

    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(EU_BAR_X, EU_BAR_Y, EU_BAR_WIDTH, EU_BAR_HEIGHT, mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable(
                    "gui.extractiveindustries.eu_buffer",
                    formatInt(getEuStored()),
                    formatInt(getMaxEuStored())
            ));
            lines.add(Component.translatable("gui.extractiveindustries.eu_rate", getEuPerTick()));
            guiGraphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
        }
    }

    protected static int parseOrDefault(String text, int fallback) {
        if (text == null || text.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    protected static String formatInt(int value) {
        return String.format("%,d", value);
    }

    protected void sendMachineConfig(int speedPercent, int diameter) {
        PacketDistributor.sendToServer(new UpdateMachineConfigPayload(menu.getBlockPos(), speedPercent, diameter));
    }

    protected abstract int getEuStored();

    protected abstract int getMaxEuStored();

    protected abstract int getEuPerTick();

    protected abstract void commitPendingConfig();

    protected abstract boolean hasPendingEdits();

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (getFocused() instanceof EditBox box && box.canConsumeInput()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                commitPendingConfig();
                box.setFocused(false);
                setFocused(null);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                onClose();
                return true;
            }
            if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (hasPendingEdits()) {
            commitPendingConfig();
        }
        super.onClose();
    }
}
