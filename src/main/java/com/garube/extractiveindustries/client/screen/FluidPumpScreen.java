package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.block.FluidPumpBlockEntity;
import com.garube.extractiveindustries.fluid.GasTooltips;
import com.garube.extractiveindustries.menu.FluidPumpMenu;
import com.garube.extractiveindustries.menu.MachineMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Screen for the {@link com.garube.extractiveindustries.block.FluidPumpBlock} showing the EU buffer
 * on the left side, fluid tank readout, pipe depth, and a configurable speed input box.
 */
public class FluidPumpScreen extends MachineScreen<FluidPumpMenu> {
    private static final int TANK_BAR_X = 34;
    private static final int TANK_BAR_Y = EU_BAR_Y;
    private static final int TANK_BAR_WIDTH = 16;
    private static final int TANK_BAR_HEIGHT = EU_BAR_HEIGHT;
    private static final int CONTENT_X = 60;

    private EditBox speedBox;
    private boolean speedDirty;
    private boolean syncingProgrammatically;

    public FluidPumpScreen(FluidPumpMenu menu, Inventory playerInventory, Component title) {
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
        renderFluidTankGauge(guiGraphics);
    }

    private void renderFluidTankGauge(GuiGraphics guiGraphics) {
        Fluid fluid = menu.getStoredFluid();
        int tint = 0xFF2F88E8;
        if (fluid != null) {
            int rawTint = IClientFluidTypeExtensions.of(fluid).getTintColor();
            tint = 0xFF000000 | (rawTint & 0x00FFFFFF);
        }
        int bottomTint = darkenColor(tint, 0.72F);

        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.tank_short"),
                leftPos + TANK_BAR_X - 1,
                topPos + 10,
                TEXT_DARK,
                false
        );
        renderVerticalBar(
                guiGraphics,
                TANK_BAR_X,
                TANK_BAR_Y,
                TANK_BAR_WIDTH,
                TANK_BAR_HEIGHT,
                menu.getFluidAmount(),
                menu.getFluidCapacity(),
                tint,
                bottomTint
        );
    }

    private static int darkenColor(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.round(((argb >> 16) & 0xFF) * factor);
        int g = Math.round(((argb >> 8) & 0xFF) * factor);
        int b = Math.round((argb & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, CONTENT_X, 9, TEXT_DARK, false);

        Fluid fluid = menu.getStoredFluid();
        Component fluidName = fluid == null
                ? Component.translatable("gui.extractiveindustries.empty")
                : new FluidStack(fluid, Math.max(1, menu.getFluidAmount())).getHoverName();
        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.fluid", fluidName),
                CONTENT_X,
                25,
                TEXT_DARK,
                false
        );
        guiGraphics.drawString(
                this.font,
                Component.translatable(
                        "gui.extractiveindustries.mb",
                        formatInt(menu.getFluidAmount()),
                        formatInt(menu.getFluidCapacity())
                ),
                CONTENT_X,
                37,
                TEXT_MUTED,
                false
        );
        guiGraphics.drawString(
                this.font,
                Component.translatable("gui.extractiveindustries.depth", menu.getPipeDepth()),
                CONTENT_X,
                49,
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

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHovering(TANK_BAR_X, TANK_BAR_Y, TANK_BAR_WIDTH, TANK_BAR_HEIGHT, mouseX, mouseY)) {
            Fluid fluid = menu.getStoredFluid();
            FluidStack fluidStack = fluid == null
                    ? FluidStack.EMPTY
                    : new FluidStack(fluid, Math.max(1, menu.getFluidAmount()));
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(fluid == null
                    ? Component.translatable("gui.extractiveindustries.empty")
                    : fluidStack.getHoverName());
            tooltip.add(Component.translatable(
                    "gui.extractiveindustries.mb",
                    formatInt(menu.getFluidAmount()),
                    formatInt(menu.getFluidCapacity())
            ));
            GasTooltips.appendGasTooltips(fluidStack, tooltip);
            guiGraphics.renderTooltip(
                    this.font,
                    tooltip,
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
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
        return (int) FluidPumpBlockEntity.EU_PER_TICK;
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
