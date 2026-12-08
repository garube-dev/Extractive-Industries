package com.garube.extractiveindustries.client.screen;

import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.block.ValveKind;
import com.garube.extractiveindustries.fluid.GasTooltips;
import com.garube.extractiveindustries.menu.ValveMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Shared client GUI screen for item, fluid, and energy inlet/outlet valves.
 */
public class ValveScreen extends AbstractContainerScreen<ValveMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;

    public static final int BAR_X = 14;
    public static final int BAR_Y = 26;
    public static final int BAR_WIDTH = 16;
    public static final int BAR_HEIGHT = 48;

    private Button autoTransferButton;
    private Button facingButton;

    public ValveScreen(ValveMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        autoTransferButton = Button.builder(
                        getAutoTransferLabel(),
                        btn -> sendMenuButton(ValveMenu.BUTTON_TOGGLE_AUTO)
                )
                .bounds(leftPos + 104, topPos + 30, 64, 18)
                .build();
        addRenderableWidget(autoTransferButton);

        facingButton = Button.builder(
                        getFacingLabel(),
                        btn -> sendMenuButton(ValveMenu.BUTTON_CYCLE_FACING)
                )
                .bounds(leftPos + 104, topPos + 52, 64, 18)
                .build();
        addRenderableWidget(facingButton);
    }

    private void sendMenuButton(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (autoTransferButton != null) {
            autoTransferButton.setMessage(getAutoTransferLabel());
        }
        if (facingButton != null) {
            facingButton.setMessage(getFacingLabel());
        }
    }

    private Component getAutoTransferLabel() {
        String key = menu.getValveKind().isInlet()
                ? (menu.isAutoTransfer() ? "gui.extractiveindustries.valve_pull_on" : "gui.extractiveindustries.valve_pull_off")
                : (menu.isAutoTransfer() ? "gui.extractiveindustries.valve_push_on" : "gui.extractiveindustries.valve_push_off");
        return Component.translatable(key);
    }

    private Component getFacingLabel() {
        return Component.translatable("gui.extractiveindustries.valve_port", capitalize(menu.getFacing().getName()));
    }

    private static String capitalize(String name) {
        if (name.isEmpty()) {
            return name;
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 2, y + imageHeight - 2, 0xFFFFFFFF);
        guiGraphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);

        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
            guiGraphics.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }

        if (menu.getValveKind().ioType() == ValveKind.IOType.FLUID) {
            Fluid fluid = menu.getStoredFluid();
            int tint = 0xFF2F88E8;
            if (fluid != null) {
                int rawTint = IClientFluidTypeExtensions.of(fluid).getTintColor();
                tint = 0xFF000000 | (rawTint & 0x00FFFFFF);
            }
            renderVerticalGauge(guiGraphics, tint, darkenColor(tint, 0.72F));
        } else if (menu.getValveKind().ioType() == ValveKind.IOType.ENERGY) {
            renderVerticalGauge(guiGraphics, 0xFF7BE842, 0xFF219638);
        }
    }

    private void renderVerticalGauge(GuiGraphics guiGraphics, int topColor, int bottomColor) {
        int x = leftPos + BAR_X;
        int y = topPos + BAR_Y;
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0xFF373737);
        guiGraphics.fill(x + 1, y + 1, x + BAR_WIDTH, y + BAR_HEIGHT, 0xFFFFFFFF);
        guiGraphics.fill(x + 1, y + 1, x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, 0xFF1A1A1A);

        int current = menu.getPrimaryAmount();
        int max = menu.getPrimaryCapacity();
        int innerHeight = BAR_HEIGHT - 2;
        if (current > 0 && max > 0) {
            int filledHeight = Mth.clamp(Math.round((current / (float) max) * innerHeight), 1, innerHeight);
            int fillTop = y + BAR_HEIGHT - 1 - filledHeight;
            guiGraphics.fillGradient(x + 1, fillTop, x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, topColor, bottomColor);
        }
        for (int q = 1; q <= 3; q++) {
            int tickY = y + 1 + (innerHeight * q) / 4;
            guiGraphics.fill(x + 1, tickY, x + 4, tickY + 1, 0x66000000);
        }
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
        guiGraphics.drawString(font, title, titleLabelX, 6, 0x404040, false);

        Component linkedText = menu.isLinked()
                ? Component.translatable("gui.extractiveindustries.valve_linked")
                : Component.translatable("gui.extractiveindustries.valve_standalone");
        int linkedColor = menu.isLinked() ? 0x2E7D32 : 0x606060;
        guiGraphics.drawString(font, linkedText, 8, 16, linkedColor, false);

        if (menu.getValveKind().ioType() == ValveKind.IOType.FLUID) {
            Fluid fluid = menu.getStoredFluid();
            Component fluidName = fluid == null
                    ? Component.translatable("gui.extractiveindustries.empty")
                    : new FluidStack(fluid, Math.max(1, menu.getPrimaryAmount())).getHoverName();
            guiGraphics.drawString(font, fluidName, 36, 33, 0x404040, false);
            guiGraphics.drawString(
                    font,
                    Component.translatable("gui.extractiveindustries.mb", formatInt(menu.getPrimaryAmount()), formatInt(menu.getPrimaryCapacity())),
                    36,
                    45,
                    0x606060,
                    false
            );
        } else if (menu.getValveKind().ioType() == ValveKind.IOType.ENERGY) {
            guiGraphics.drawString(
                    font,
                    Component.literal(formatInt(menu.getPrimaryAmount()) + " EU"),
                    36,
                    33,
                    0x404040,
                    false
            );
            guiGraphics.drawString(
                    font,
                    Component.literal("/ " + formatInt(menu.getPrimaryCapacity()) + " EU"),
                    36,
                    45,
                    0x606060,
                    false
            );
        }

        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderGaugeTooltip(guiGraphics, mouseX, mouseY);
    }

    private void renderGaugeTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!isHovering(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, mouseX, mouseY)) {
            return;
        }
        if (menu.getValveKind().ioType() == ValveKind.IOType.FLUID) {
            Fluid fluid = menu.getStoredFluid();
            FluidStack fluidStack = fluid == null
                    ? FluidStack.EMPTY
                    : new FluidStack(fluid, Math.max(1, menu.getPrimaryAmount()));
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(fluid == null
                    ? Component.translatable("gui.extractiveindustries.empty")
                    : fluidStack.getHoverName());
            tooltip.add(Component.translatable(
                    "gui.extractiveindustries.mb",
                    formatInt(menu.getPrimaryAmount()),
                    formatInt(menu.getPrimaryCapacity())
            ));
            GasTooltips.appendGasTooltips(fluidStack, tooltip);
            guiGraphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
        } else if (menu.getValveKind().ioType() == ValveKind.IOType.ENERGY) {
            int ratio = Math.max(1, Config.FE_PER_EU.getAsInt());
            long feStored = (long) menu.getPrimaryAmount() * ratio;
            long feMax = (long) menu.getPrimaryCapacity() * ratio;
            List<Component> tooltip = List.of(
                    Component.translatable(
                            "gui.extractiveindustries.eu_buffer",
                            formatInt(menu.getPrimaryAmount()),
                            formatInt(menu.getPrimaryCapacity())
                    ),
                    Component.translatable(
                            "gui.extractiveindustries.valve_fe_buffer",
                            String.format("%,d", feStored),
                            String.format("%,d", feMax)
                    )
            );
            guiGraphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    private static String formatInt(int value) {
        return String.format("%,d", value);
    }
}
