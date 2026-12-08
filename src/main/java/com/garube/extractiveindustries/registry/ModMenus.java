package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.menu.FluidPumpMenu;
import com.garube.extractiveindustries.menu.MultiblockMachineMenu;
import com.garube.extractiveindustries.menu.QuarryMenu;
import com.garube.extractiveindustries.menu.TunnelBorerMenu;
import com.garube.extractiveindustries.menu.ValveMenu;
import com.garube.extractiveindustries.menu.WellDrillerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ExtractiveIndustries.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FluidPumpMenu>> FLUID_PUMP =
            MENUS.register("fluid_pump", () -> IMenuTypeExtension.create(FluidPumpMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<QuarryMenu>> QUARRY =
            MENUS.register("quarry", () -> IMenuTypeExtension.create(QuarryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<WellDrillerMenu>> WELL_DRILLER =
            MENUS.register("well_driller", () -> IMenuTypeExtension.create(WellDrillerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<TunnelBorerMenu>> TUNNEL_BORER =
            MENUS.register("tunnel_borer", () -> IMenuTypeExtension.create(TunnelBorerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MultiblockMachineMenu>> MULTIBLOCK_MACHINE =
            MENUS.register("multiblock_machine", () -> IMenuTypeExtension.create(MultiblockMachineMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ValveMenu>> VALVE =
            MENUS.register("valve", () -> IMenuTypeExtension.create(ValveMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
