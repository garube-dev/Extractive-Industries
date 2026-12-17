package com.garube.extractiveindustries;

import com.garube.extractiveindustries.block.ChemicalTooltips;
import com.garube.extractiveindustries.chemistry.ChemicalSaltItem;
import com.garube.extractiveindustries.client.datagen.ModDataGenClient;
import com.garube.extractiveindustries.client.model.BorosilicateTankCtmModel;
import com.garube.extractiveindustries.client.model.GasBucketModel;
import com.garube.extractiveindustries.client.renderer.BorosilicateTankRenderer;
import com.garube.extractiveindustries.client.renderer.PrimedExplosiveRenderer;
import com.garube.extractiveindustries.client.renderer.QuarryRenderer;
import com.garube.extractiveindustries.client.renderer.TunnelBorerRenderer;
import com.garube.extractiveindustries.client.screen.FluidPumpScreen;
import com.garube.extractiveindustries.client.screen.MultiblockMachineScreen;
import com.garube.extractiveindustries.client.screen.QuarryScreen;
import com.garube.extractiveindustries.client.screen.TunnelBorerScreen;
import com.garube.extractiveindustries.client.screen.ValveScreen;
import com.garube.extractiveindustries.client.screen.WellDrillerScreen;
import com.garube.extractiveindustries.datagen.ModDataGenServer;
import com.garube.extractiveindustries.datagen.RuntimeDataGen;
import com.garube.extractiveindustries.fluid.CustomFluidType;
import com.garube.extractiveindustries.fluid.GasTooltips;
import com.garube.extractiveindustries.fluid.SolutionHelper;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModEntities;
import com.garube.extractiveindustries.registry.ModFluidTypes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.joml.Vector3f;

@Mod(value = ExtractiveIndustries.MODID, dist = Dist.CLIENT)
public class ExtractiveIndustriesClient {
    public ExtractiveIndustriesClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(ExtractiveIndustriesClient::onGatherData);
        modEventBus.addListener(EventPriority.HIGH, ExtractiveIndustriesClient::onAddPackFinders);
        modEventBus.addListener(ExtractiveIndustriesClient::onClientSetup);
        modEventBus.addListener(ExtractiveIndustriesClient::onRegisterClientExtensions);
        modEventBus.addListener(ExtractiveIndustriesClient::onRegisterItemColors);
        modEventBus.addListener(ExtractiveIndustriesClient::onRegisterRenderers);
        modEventBus.addListener(ExtractiveIndustriesClient::onRegisterGeometryLoaders);
        modEventBus.addListener(ExtractiveIndustriesClient::onRegisterMenuScreens);
        NeoForge.EVENT_BUS.addListener(ExtractiveIndustriesClient::onItemTooltip);
    }

    private static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(BorosilicateTankCtmModel.LOADER_ID, BorosilicateTankCtmModel.Loader.INSTANCE);
        event.register(GasBucketModel.LOADER_ID, GasBucketModel.Loader.INSTANCE);
    }

    private static void onGatherData(GatherDataEvent event) {
        if (event.includeClient()) {
            ModDataGenClient.configure(
                    event.getGenerator(),
                    event.getExistingFileHelper(),
                    event.getLookupProvider(),
                    true,
                    false
            );
        }
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES && StartupConfig.DATAGEN_ON_STARTUP.getAsBoolean()) {
            RuntimeDataGen.run(ModDataGenClient::configure, ModDataGenServer::configure);
        }
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.FLUID_PUMP.get(), FluidPumpScreen::new);
        event.register(ModMenus.QUARRY.get(), QuarryScreen::new);
        event.register(ModMenus.WELL_DRILLER.get(), WellDrillerScreen::new);
        event.register(ModMenus.TUNNEL_BORER.get(), TunnelBorerScreen::new);
        event.register(ModMenus.MULTIBLOCK_MACHINE.get(), MultiblockMachineScreen::new);
        event.register(ModMenus.VALVE.get(), ValveScreen::new);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.QUARRY.get(), QuarryRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TUNNEL_BORER.get(), TunnelBorerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BOROSILICATE_TANK.get(), BorosilicateTankRenderer::new);
        event.registerEntityRenderer(ModEntities.PRIMED_EXPLOSIVE.get(), PrimedExplosiveRenderer::new);
        event.<net.minecraft.world.entity.vehicle.MinecartTNT>registerEntityRenderer(
                ModEntities.EXPLOSIVE_MINECART.get(),
                net.minecraft.client.renderer.entity.TntMinecartRenderer::new
        );
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        ChemicalTooltips.appendChemicalTooltips(
                event.getItemStack(),
                event.getToolTip(),
                net.minecraft.client.gui.screens.Screen.hasShiftDown()
        );
        FluidUtil.getFluidContained(event.getItemStack())
                .ifPresent(fluidStack -> {
                    GasTooltips.appendGasTooltips(fluidStack, event.getToolTip());
                    SolutionHelper.getSolution(fluidStack).appendTooltips(fluidStack, event.getToolTip());
                });
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (ModFluids.FluidEntry entry : ModFluids.entries()) {
                if (entry.gas() || (entry.fluidType().get().getTintColor() >>> 24) < 0xFF) {
                    ItemBlockRenderTypes.setRenderLayer(entry.source().get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(entry.flowing().get(), RenderType.translucent());
                }
            }
            ItemBlockRenderTypes.setRenderLayer(ModFluids.SOLUTION.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_SOLUTION.get(), RenderType.translucent());
        });
    }

    private static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        for (DeferredHolder<net.neoforged.neoforge.fluids.FluidType, CustomFluidType> fluidType : ModFluidTypes.ALL) {
            registerFluidExtensions(event, fluidType.get());
        }
        registerSolutionFluidExtensions(event, ModFluidTypes.SOLUTION.get());
    }

    private static void registerSolutionFluidExtensions(
            RegisterClientExtensionsEvent event,
            CustomFluidType fluidType
    ) {
        event.registerFluidType(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return fluidType.getStillTexture();
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return fluidType.getFlowingTexture();
                    }

                    @Override
                    public ResourceLocation getOverlayTexture() {
                        return fluidType.getOverlayTexture();
                    }

                    @Override
                    public int getTintColor() {
                        return fluidType.getTintColor();
                    }

                    @Override
                    public int getTintColor(FluidStack stack) {
                        return SolutionHelper.getSolution(stack).computeTintColor();
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor
                    ) {
                        return fluidType.getFogColor();
                    }
                },
                fluidType
        );
    }

    private static void registerFluidExtensions(RegisterClientExtensionsEvent event, CustomFluidType fluidType) {
        event.registerFluidType(
                new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return fluidType.getStillTexture();
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return fluidType.getFlowingTexture();
                    }

                    @Override
                    public ResourceLocation getOverlayTexture() {
                        return fluidType.getOverlayTexture();
                    }

                    @Override
                    public int getTintColor() {
                        return fluidType.getTintColor();
                    }

                    @Override
                    public Vector3f modifyFogColor(
                            Camera camera,
                            float partialTick,
                            ClientLevel level,
                            int renderDistance,
                            float darkenWorldAmount,
                            Vector3f fluidFogColor
                    ) {
                        return fluidType.getFogColor();
                    }
                },
                fluidType
        );
    }

    private static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        List<Item> bucketItems = new ArrayList<>(ModItems.BUCKETS.size() + 1);
        for (var holder : ModItems.BUCKETS) {
            bucketItems.add(holder.get());
        }
        bucketItems.add(ModItems.SOLUTION_BUCKET.get());
        event.register(new DynamicFluidContainerModel.Colors(), bucketItems.toArray(Item[]::new));
        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? ChemicalSaltItem.getSaltData(stack).getTintColor() : 0xFFFFFFFF,
                ModItems.CHEMICAL_SALT.get(),
                ModItems.TINY_CHEMICAL_SALT.get()
        );
    }
}
