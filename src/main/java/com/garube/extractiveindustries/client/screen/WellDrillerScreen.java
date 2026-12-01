package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.block.WellDrillerBlockEntity;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.menu.WellDrillerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen for the {@link com.garube.extractiveindustries.block.WellDrillerBlock} showing the EU buffer
 * on the left side, drill depth/status, and a configurable speed input box.
 */
public class WellDrillerScreen extends MachineScreen<WellDrillerMenu> {
    private static final int CONTENT_X = 38;

    private EditBox speedBox;
    private boolean speedDirty;
    private boolean syncingProgrammatically;

    public WellDrillerScreen(WellDrillerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        speedDirty = false;
        speedBox = createNumericBox(CONTENT_X + 58, 66, 46, menu.getSpeedPercent(), 4);
        speedBox.setResponder(text -> {
            if (!syncingProgrammatically) {
                speedDirty = true;
            }
        });
        createApplyButton(148, 102, 56, this::commitPendingConfig);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (speedBox != null && !speedDirty && !speedBox.isFocused()) {
            String serverSpeed = Integer.toString(menu.getSpeedPercent());
            if (!serverSpeed.equals(speedBox.getValue())) {
                syncingProgrammatically = true;
                speedBox.setValue(serverSpeed);
                syncingProgrammatically = false;
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);
        renderEuGauge(guiGraphics, menu.getEuStored(), menu.getMaxEuStored());
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, CONTENT_X, 9, TEXT_DARK, false);
        guiGraphics.drawString(this.font, getStatusText(), CONTENT_X, 26, TEXT_DARK, false);
        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.depth", menu.getDrillDepth()),
                CONTENT_X,
                42,
                TEXT_DARK,
                false
        );

        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.speed"),
                CONTENT_X,
                70,
                TEXT_DARK,
                false
        );
        guiGraphics.drawString(this.font, "%", CONTENT_X + 108, 70, TEXT_DARK, false);
        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.pump_rate", menu.getEffectiveTicks()),
                CONTENT_X,
                88,
                TEXT_MUTED,
                false
        );
    }

    private Component getStatusText() {
        return switch (menu.getStatusCode()) {
            case WellDrillerMenu.STATUS_FINISHED -> Component.translatable("gui.extractiveindustries.status.finished");
            case WellDrillerMenu.STATUS_LOW_POWER -> Component.translatable("gui.extractiveindustries.status.low_power");
            case WellDrillerMenu.STATUS_BUFFER_FULL -> Component.translatable("gui.extractiveindustries.status.buffer_full");
            default -> Component.translatable("gui.extractiveindustries.status.drilling", menu.getTargetY());
        };
    }

    @Override
    protected int getEuStored() {
        return menu.getEuStored();
    }

    @Override
    protected int getMaxEuStored() {
        return menu.getMaxEuStored();
    }

    @Override
    protected int getEuPerTick() {
        return (int) WellDrillerBlockEntity.EU_PER_TICK;
    }

    @Override
    protected boolean hasPendingEdits() {
        return speedDirty;
    }

    @Override
    protected void commitPendingConfig() {
        int parsedSpeed = MachineMenu.clampSpeedPercent(
                parseOrDefault(speedBox != null ? speedBox.getValue() : null, menu.getSpeedPercent())
        );
        if (speedBox != null) {
            syncingProgrammatically = true;
            speedBox.setValue(Integer.toString(parsedSpeed));
            syncingProgrammatically = false;
        }
        speedDirty = false;
        sendMachineConfig(parsedSpeed, -1);
    }
}
