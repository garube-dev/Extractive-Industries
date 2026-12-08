package com.garube.extractiveindustries.compat.jei;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.recipe.MultiblockRecipes.MultiblockRecipe;
import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * JEI recipe category shared across all 3x3x3 multiblock machines.
 */
public class MultiblockRecipeCategory implements IRecipeCategory<MultiblockRecipe> {
    private static final int WIDTH = 150;
    private static final int HEIGHT = 54;

    private static final Map<MultiblockMachineType, RecipeType<MultiblockRecipe>> RECIPE_TYPES = createRecipeTypes();

    private final MultiblockMachineType machineType;
    private final RecipeType<MultiblockRecipe> recipeType;
    private final IDrawable icon;
    private final IDrawableStatic slotDrawable;
    private final IDrawableStatic emptyArrow;
    private final IDrawableAnimated animatedArrow;
    private final Component title;

    public MultiblockRecipeCategory(IGuiHelper guiHelper, MultiblockMachineType machineType) {
        this.machineType = machineType;
        this.recipeType = recipeType(machineType);
        Block controller = controllerBlock(machineType);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(controller));
        this.slotDrawable = guiHelper.getSlotDrawable();
        this.emptyArrow = guiHelper.getRecipeArrow();
        this.animatedArrow = guiHelper.createAnimatedRecipeArrow(160);
        this.title = controller.getName();
    }

    private static Map<MultiblockMachineType, RecipeType<MultiblockRecipe>> createRecipeTypes() {
        Map<MultiblockMachineType, RecipeType<MultiblockRecipe>> map = new EnumMap<>(MultiblockMachineType.class);
        for (MultiblockMachineType type : MultiblockMachineType.values()) {
            map.put(type, RecipeType.create(ExtractiveIndustries.MODID, type.id(), MultiblockRecipe.class));
        }
        return Map.copyOf(map);
    }

    public static RecipeType<MultiblockRecipe> recipeType(MultiblockMachineType type) {
        return RECIPE_TYPES.get(type);
    }

    public static Block controllerBlock(MultiblockMachineType type) {
        return switch (type) {
            case COKE_OVEN -> ModBlocks.COKE_OVEN.get();
            case ALLOY_FOUNDRY -> ModBlocks.ALLOY_FOUNDRY.get();
            case BLAST_FURNACE -> ModBlocks.BLAST_FURNACE.get();
            case KILN -> ModBlocks.KILN.get();
            case CHARCOAL_FURNACE -> ModBlocks.CHARCOAL_FURNACE.get();
        };
    }

    @Override
    public RecipeType<MultiblockRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MultiblockRecipe recipe, IFocusGroup focuses) {
        int inputAX = machineType.dualInput() ? 8 : 18;
        builder.addSlot(RecipeIngredientRole.INPUT, inputAX, 14)
                .addItemStacks(recipe.getDisplayInputsA());

        if (machineType.dualInput()) {
            List<ItemStack> inputsB = recipe.getDisplayInputsB();
            var slotB = builder.addSlot(RecipeIngredientRole.INPUT, 28, 14);
            if (!inputsB.isEmpty()) {
                slotB.addItemStacks(inputsB);
            }
        }

        if (machineType.dualOutput()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 96, 14)
                    .addItemStack(recipe.outputA());
            var outB = builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 14);
            if (!recipe.outputB().isEmpty()) {
                outB.addItemStack(recipe.outputB());
            }
        } else {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 102, 14)
                    .addItemStack(recipe.outputA());
        }
    }

    @Override
    public void draw(
            MultiblockRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        int inputAX = machineType.dualInput() ? 8 : 18;
        slotDrawable.draw(guiGraphics, inputAX - 1, 13);
        if (machineType.dualInput()) {
            slotDrawable.draw(guiGraphics, 27, 13);
        }
        if (machineType.dualOutput()) {
            slotDrawable.draw(guiGraphics, 95, 13);
            slotDrawable.draw(guiGraphics, 117, 13);
        } else {
            slotDrawable.draw(guiGraphics, 101, 13);
        }

        int arrowX = 58;
        int arrowY = 14;
        emptyArrow.draw(guiGraphics, arrowX, arrowY);
        animatedArrow.draw(guiGraphics, arrowX, arrowY);

        Font font = Minecraft.getInstance().font;
        String seconds = String.format(Locale.ROOT, "%.1f", recipe.processTicks() / 20.0);
        Component timeText = Component.translatable(
                "jei.extractiveindustries.recipe_ticks",
                seconds,
                recipe.processTicks()
        );
        int textWidth = font.width(timeText);
        guiGraphics.drawString(font, timeText, (WIDTH - textWidth) / 2, 38, 0x555555, false);
    }
}
