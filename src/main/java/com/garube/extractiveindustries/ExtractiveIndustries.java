package com.garube.extractiveindustries;

import com.garube.extractiveindustries.block.CombustibleEvents;
import com.garube.extractiveindustries.block.ExplosiveBlock;
import com.garube.extractiveindustries.compat.guideme.EiGuideCompat;
import com.garube.extractiveindustries.datagen.DataGenerators;
import com.garube.extractiveindustries.datagen.ModDataGenServer;
import com.garube.extractiveindustries.datagen.RuntimeDataGen;
import com.garube.extractiveindustries.entity.PrimedExplosiveEntity;
import com.garube.extractiveindustries.gametest.FluidGameTests;
import com.garube.extractiveindustries.gametest.QuarryGameTests;
import com.garube.extractiveindustries.gametest.ValveGameTests;
import com.garube.extractiveindustries.gametest.WorldGenGameTests;
import com.garube.extractiveindustries.guidebook.GuidebookEvents;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.network.ModNetworking;
import com.garube.extractiveindustries.registry.ModArmorMaterials;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModCapabilities;
import com.garube.extractiveindustries.registry.ModCreativeTabs;
import com.garube.extractiveindustries.registry.ModDataComponents;
import com.garube.extractiveindustries.registry.ModEntities;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.registry.ModFluidTypes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMenus;
import com.garube.extractiveindustries.registry.ModRecipes;
import com.garube.extractiveindustries.resource.GeneratedPathPackResources;
import com.garube.extractiveindustries.worldgen.SaltFlatWorldGen;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;

@Mod(ExtractiveIndustries.MODID)
public class ExtractiveIndustries {
    public static final String MODID = "extractiveindustries";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ExtractiveIndustries(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.STARTUP, StartupConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        MaterialRegistry.init();
        EiGuideCompat.init();

        ModDataComponents.register(modEventBus);
        ModFluidTypes.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModArmorMaterials.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModCapabilities.register(modEventBus);
        modEventBus.addListener(ExtractiveIndustries::onCommonSetup);
        modEventBus.addListener(DataGenerators::gatherData);
        modEventBus.addListener(ExtractiveIndustries::onAddPackFinders);
        modEventBus.addListener(ModNetworking::registerPayloads);
        modEventBus.addListener(FluidGameTests::registerGameTests);
        modEventBus.addListener(QuarryGameTests::registerGameTests);
        modEventBus.addListener(ValveGameTests::registerGameTests);
        modEventBus.addListener(WorldGenGameTests::registerGameTests);
        NeoForge.EVENT_BUS.addListener(CombustibleEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(SaltFlatWorldGen::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(GuidebookEvents::onPlayerLoggedIn);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (var blockHolder : ModBlocks.EXPLOSIVES) {
                ExplosiveBlock explosiveBlock = blockHolder.get();
                DispenserBlock.registerBehavior(explosiveBlock.asItem(), new DefaultDispenseItemBehavior() {
                    @Override
                    protected ItemStack execute(BlockSource source, ItemStack stack) {
                        Level level = source.level();
                        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                        ExplosiveBlock.ExplosiveType type = explosiveBlock.getExplosiveType();
                        int fuse = type.isInstant() ? 1 : type.fuseTicks();
                        PrimedExplosiveEntity entity = new PrimedExplosiveEntity(
                                level,
                                pos.getX() + 0.5,
                                pos.getY(),
                                pos.getZ() + 0.5,
                                null,
                                explosiveBlock.defaultBlockState(),
                                type.radius(),
                                fuse,
                                type
                        );
                        level.addFreshEntity(entity);
                        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.gameEvent(null, GameEvent.ENTITY_PLACE, pos);
                        stack.shrink(1);
                        return stack;
                    }
                });
            }
        });
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER
                && event.getPackType() == PackType.SERVER_DATA
                && StartupConfig.DATAGEN_ON_STARTUP.getAsBoolean()) {
            RuntimeDataGen.run(ModDataGenServer::configure);
        }

        if (StartupConfig.LOAD_RUNTIME_GENERATED_RESOURCES.getAsBoolean()) {
            Path generatedRoot = FMLPaths.GAMEDIR.get()
                    .resolve(MODID)
                    .resolve("generated_resources");
            PackType packType = event.getPackType();
            PackLocationInfo info = new PackLocationInfo(
                    MODID + "/generated_resources",
                    Component.literal("Extractive Industries Generated Resources"),
                    PackSource.BUILT_IN,
                    Optional.empty()
            );
            Pack pack = Pack.readMetaAndCreate(
                    info,
                    new Pack.ResourcesSupplier() {
                        @Override
                        public PackResources openPrimary(PackLocationInfo loc) {
                            return new GeneratedPathPackResources(loc, generatedRoot, packType);
                        }

                        @Override
                        public PackResources openFull(PackLocationInfo loc, Pack.Metadata metadata) {
                            return new GeneratedPathPackResources(loc, generatedRoot, packType);
                        }
                    },
                    packType,
                    new PackSelectionConfig(true, Pack.Position.TOP, false)
            );
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
