package com.garube.extractiveindustries.chemistry;

import com.garube.extractiveindustries.fluid.SolutionHelper;
import com.garube.extractiveindustries.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Generic data-component-backed salt dust item for representing any {@link PotentialSalt}
 * without registering thousands of individual block/item IDs.
 */
public class ChemicalSaltItem extends Item {
    private final boolean tiny;

    public ChemicalSaltItem(Properties properties, boolean tiny) {
        super(properties);
        this.tiny = tiny;
    }

    public boolean isTiny() {
        return tiny;
    }

    public static SaltItemData getSaltData(ItemStack stack) {
        if (stack.isEmpty()) {
            return SaltItemData.EMPTY;
        }
        return stack.getOrDefault(ModDataComponents.CHEMICAL_SALT.get(), SaltItemData.EMPTY);
    }

    @Override
    public Component getName(ItemStack stack) {
        SaltItemData data = getSaltData(stack);
        if (data.isEmpty()) {
            return super.getName(stack);
        }
        PotentialSalt resolved = data.resolve();
        String baseName = resolved != null ? resolved.englishName() : SolutionHelper.formatSaltName(data.saltId());
        return Component.literal((tiny ? "Tiny " : "") + baseName + " Dust");
    }
}
