package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.menu.TunnelBorerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen for the {@link com.garube.extractiveindustries.block.TunnelBorerBlock} showing the EU buffer
 * on the left side, tunnel boring progress, and boxes to adjust speed and tunnel diameter.
 */
public class TunnelBorerScreen extends MachineScreen<TunnelBorerMenu> {
    private static final int CONTENT_X = 38;

    private EditBox speedBox;
    private EditBox diameterBox;
    private boolean speedDirty;
    private boolean diameterDirty;
    private boolean syncingProgrammatically;

    public TunnelBorerScreen(TunnelBorerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        speedDirty = false;
        diameterDirty = false;

        speedBox = createNumericBox(CONTENT_X + 64, 50, 46, menu.getSpeedPercent(), 4);
        speedBox.setResponder(text -> {
            if (!syncingProgrammatically) {
                speedDirty = true;
            }
        });

        diameterBox = createNumericBox(CONTENT_X + 64, 72, 46, menu.getDiameter(), 2);
        diameterBox.setResponder(text -> {
            if (!syncingProgrammatically) {
                diameterDirty = true;
            }
        });

        createApplyButton(148, 104, 56, this::commitPendingConfig);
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
        if (diameterBox != null && !diameterDirty && !diameterBox.isFocused()) {
            String serverDiameter = Integer.toString(menu.getDiameter());
            if (!serverDiameter.equals(diameterBox.getValue())) {
                syncingProgrammatically = true;
                diameterBox.setValue(serverDiameter);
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
        guiGraphics.drawString(this.font, getStatusText(), CONTENT_X, 24, TEXT_DARK, false);
        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.area", menu.getDiameter(), menu.getDiameter()),
                CONTENT_X,
                36,
                TEXT_MUTED,
                false
        );

        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.speed"),
                CONTENT_X,
                54,
                TEXT_DARK,
                false
        );
        guiGraphics.drawString(this.font, "%", CONTENT_X + 114, 54, TEXT_DARK, false);

        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.diameter"),
                CONTENT_X,
                76,
                TEXT_DARK,
                false
        );
        int previewDiameter = Mth.clamp(
                parseOrDefault(diameterBox != null ? diameterBox.getValue() : null, menu.getDiameter()),
                TunnelBorerBlockEntity.MIN_DIAMETER,
                TunnelBorerBlockEntity.MAX_DIAMETER
        );
        guiGraphics.drawString(
                this.font,
                "(" + previewDiameter + "x" + previewDiameter + ")",
                CONTENT_X + 114,
                76,
                TEXT_MUTED,
                false
        );

        guiGraphics.drawString(
                this.font,
                Component.translatable(
                        "gui.extractiveindustries.quarry_rate",
                        menu.getEffectiveMineTicks(),
                        menu.getEffectiveFrameTicks()
                ),
                CONTENT_X,
                109,
                TEXT_MUTED,
                false
        );
    }

    private Component getStatusText() {
        return switch (menu.getStatusCode()) {
            case TunnelBorerMenu.STATUS_FINISHED -> Component.translatable("gui.extractiveindustries.status.finished");
            case TunnelBorerMenu.STATUS_LOW_POWER -> Component.translatable("gui.extractiveindustries.status.low_power");
            case TunnelBorerMenu.STATUS_BUFFER_FULL -> Component.translatable("gui.extractiveindustries.status.buffer_full");
            case TunnelBorerMenu.STATUS_BUILDING_FRAME -> Component.translatable(
                    "gui.extractiveindustries.status.building_frame",
                    menu.getStatusArg(),
                    menu.getProgressTotal()
            );
            default -> Component.translatable(
                    "gui.extractiveindustries.status.boring",
                    menu.getStatusArg(),
                    menu.getProgressTotal()
            );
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
        return (int) TunnelBorerBlockEntity.EU_PER_TICK;
    }

    @Override
    protected boolean hasPendingEdits() {
        return speedDirty || diameterDirty;
    }

    @Override
    protected void commitPendingConfig() {
        int parsedSpeed = MachineMenu.clampSpeedPercent(
                parseOrDefault(speedBox != null ? speedBox.getValue() : null, menu.getSpeedPercent())
        );
        int parsedDiameter = Mth.clamp(
                parseOrDefault(diameterBox != null ? diameterBox.getValue() : null, menu.getDiameter()),
                TunnelBorerBlockEntity.MIN_DIAMETER,
                TunnelBorerBlockEntity.MAX_DIAMETER
        );

        syncingProgrammatically = true;
        if (speedBox != null) {
            speedBox.setValue(Integer.toString(parsedSpeed));
        }
        if (diameterBox != null) {
            diameterBox.setValue(Integer.toString(parsedDiameter));
        }
        syncingProgrammatically = false;

        speedDirty = false;
        diameterDirty = false;
        sendMachineConfig(parsedSpeed, parsedDiameter);
    }
}
