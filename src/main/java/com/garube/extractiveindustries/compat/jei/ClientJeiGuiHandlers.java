package com.garube.extractiveindustries.compat.jei;

import com.garube.extractiveindustries.client.screen.FluidPumpScreen;
import com.garube.extractiveindustries.client.screen.MultiblockMachineScreen;
import com.garube.extractiveindustries.client.screen.ValveScreen;
import com.garube.extractiveindustries.recipe.MultiblockRecipes.MultiblockRecipe;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client-only JEI GUI handler registrations (clickable recipe arrows and fluid tank gauges).
 */
final class ClientJeiGuiHandlers {
    private ClientJeiGuiHandlers() {
    }

    static void register(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MultiblockMachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(
                    MultiblockMachineScreen screen,
                    double guiMouseX,
                    double guiMouseY
            ) {
                RecipeType<MultiblockRecipe> recipeType =
                        MultiblockRecipeCategory.recipeType(screen.getMenu().getMachineType());
                return List.of(new IGuiClickableArea() {
                    private final Rect2i area = new Rect2i(
                            MultiblockMachineScreen.ARROW_X,
                            MultiblockMachineScreen.ARROW_Y,
                            MultiblockMachineScreen.ARROW_WIDTH,
                            MultiblockMachineScreen.ARROW_HEIGHT
                    );

                    @Override
                    public Rect2i getArea() {
                        return area;
                    }

                    @Override
                    public boolean isTooltipEnabled() {
                        return true;
                    }

                    @Override
                    public void getTooltip(ITooltipBuilder tooltip) {
                        tooltip.add(Component.translatable("jei.extractiveindustries.show_recipes"));
                        if (screen.getMenu().getProgress() > 0) {
                            tooltip.add(Component.translatable(
                                    "gui.extractiveindustries.multiblock_progress",
                                    screen.getMenu().getProgress(),
                                    screen.getMenu().getMaxProgress()
                            ));
                        }
                    }

                    @Override
                    public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                        recipesGui.showTypes(List.of(recipeType));
                    }
                });
            }
        });

        registration.addGuiContainerHandler(FluidPumpScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    IClickableIngredientFactory factory,
                    FluidPumpScreen screen,
                    double mouseX,
                    double mouseY
            ) {
                int x = screen.getGuiLeft() + FluidPumpScreen.TANK_BAR_X;
                int y = screen.getGuiTop() + FluidPumpScreen.TANK_BAR_Y;
                if (mouseX < x || mouseX >= x + FluidPumpScreen.TANK_BAR_WIDTH
                        || mouseY < y || mouseY >= y + FluidPumpScreen.TANK_BAR_HEIGHT) {
                    return Optional.empty();
                }
                Fluid fluid = screen.getMenu().getStoredFluid();
                if (fluid == null || screen.getMenu().getFluidAmount() <= 0) {
                    return Optional.empty();
                }
                FluidStack stack = new FluidStack(fluid, screen.getMenu().getFluidAmount());
                return factory.createBuilder(NeoForgeTypes.FLUID_STACK, stack)
                        .buildWithArea(x, y, FluidPumpScreen.TANK_BAR_WIDTH, FluidPumpScreen.TANK_BAR_HEIGHT);
            }
        });

        registration.addGuiContainerHandler(ValveScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    IClickableIngredientFactory factory,
                    ValveScreen screen,
                    double mouseX,
                    double mouseY
            ) {
                if (screen.getMenu().getValveKind().ioType() != com.garube.extractiveindustries.block.ValveKind.IOType.FLUID) {
                    return Optional.empty();
                }
                int x = screen.getGuiLeft() + ValveScreen.BAR_X;
                int y = screen.getGuiTop() + ValveScreen.BAR_Y;
                if (mouseX < x || mouseX >= x + ValveScreen.BAR_WIDTH
                        || mouseY < y || mouseY >= y + ValveScreen.BAR_HEIGHT) {
                    return Optional.empty();
                }
                Fluid fluid = screen.getMenu().getStoredFluid();
                if (fluid == null || screen.getMenu().getPrimaryAmount() <= 0) {
                    return Optional.empty();
                }
                FluidStack stack = new FluidStack(fluid, screen.getMenu().getPrimaryAmount());
                return factory.createBuilder(NeoForgeTypes.FLUID_STACK, stack)
                        .buildWithArea(x, y, ValveScreen.BAR_WIDTH, ValveScreen.BAR_HEIGHT);
            }
        });
    }
}
