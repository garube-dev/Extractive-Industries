package com.garube.extractiveindustries.client.model;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.math.Transformation;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.client.model.SimpleModelState;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.joml.Quaternionf;

/**
 * Wraps NeoForge's {@link DynamicFluidContainerModel} so gas buckets are always rendered upside down
 * regardless of fluid density.
 */
public final class GasBucketModel implements IUnbakedGeometry<GasBucketModel> {
    public static final ResourceLocation LOADER_ID = ExtractiveIndustries.id("gas_bucket");
    private static final Transformation UPSIDE_DOWN =
            new Transformation(null, new Quaternionf(0, 0, 1, 0), null, null);

    private final DynamicFluidContainerModel inner;

    private GasBucketModel(DynamicFluidContainerModel inner) {
        this.inner = inner;
    }

    @Override
    public BakedModel bake(
            IGeometryBakingContext context,
            ModelBaker baker,
            Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState,
            ItemOverrides overrides
    ) {
        ModelState flippedState = new SimpleModelState(
                modelState.getRotation().compose(UPSIDE_DOWN),
                modelState.isUvLocked()
        );
        BakedModel baked = inner.bake(context, baker, spriteGetter, flippedState, overrides);
        // Disable NeoForge's ContainedFluidOverrideHandler re-bake so it doesn't reset rotation to X0_Y0.
        return new BakedModelWrapper<>(baked) {
            @Override
            public ItemOverrides getOverrides() {
                return ItemOverrides.EMPTY;
            }
        };
    }

    public static final class Loader implements IGeometryLoader<GasBucketModel> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public GasBucketModel read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) {
            JsonObject copy = jsonObject.deepCopy();
            copy.addProperty("flip_gas", false);
            DynamicFluidContainerModel model =
                    DynamicFluidContainerModel.Loader.INSTANCE.read(copy, deserializationContext);
            return new GasBucketModel(model);
        }
    }
}
