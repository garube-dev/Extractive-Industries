package com.garube.extractiveindustries.client.model;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.BorosilicateTankCtm;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Dynamic 47-tile connected-texture model for {@code borosilicate_tank}.
 */
public final class BorosilicateTankCtmModel {
    public static final ResourceLocation LOADER_ID =
            ResourceLocation.fromNamespaceAndPath(ExtractiveIndustries.MODID, BorosilicateTankCtm.LOADER_NAME);
    public static final ModelProperty<int[]> CTM_TILES = new ModelProperty<>();

    private BorosilicateTankCtmModel() {
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public Geometry read(JsonObject jsonObject, JsonDeserializationContext deserializationContext)
                throws JsonParseException {
            return new Geometry();
        }
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        @SuppressWarnings("unchecked")
        public BakedModel bake(
                IGeometryBakingContext context,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState,
                ItemOverrides overrides
        ) {
            TextureAtlasSprite[] sprites = new TextureAtlasSprite[BorosilicateTankCtm.TILE_COUNT];
            for (int tile = 0; tile < BorosilicateTankCtm.TILE_COUNT; tile++) {
                ResourceLocation texLoc = ResourceLocation.fromNamespaceAndPath(
                        ExtractiveIndustries.MODID,
                        "block/" + BorosilicateTankCtm.textureNameForTile(tile)
                );
                sprites[tile] = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, texLoc));
            }

            FaceBakery faceBakery = new FaceBakery();
            Vector3f from = new Vector3f(0.0F, 0.0F, 0.0F);
            Vector3f to = new Vector3f(16.0F, 16.0F, 16.0F);
            BlockFaceUV uv = new BlockFaceUV(new float[] { 0.0F, 0.0F, 16.0F, 16.0F }, 0);

            List<BakedQuad>[][] quads = new List[Direction.values().length][BorosilicateTankCtm.TILE_COUNT];
            for (Direction dir : Direction.values()) {
                BlockElementFace face = new BlockElementFace(dir, BlockElementFace.NO_TINT, "ctm", uv);
                int dirIndex = dir.get3DDataValue();
                for (int tile = 0; tile < BorosilicateTankCtm.TILE_COUNT; tile++) {
                    BakedQuad bakedQuad = faceBakery.bakeQuad(
                            from, to, face, sprites[tile], dir, BlockModelRotation.X0_Y0, null, true
                    );
                    quads[dirIndex][tile] = List.of(bakedQuad);
                }
            }

            ResourceLocation hint = context.getRenderTypeHint();
            RenderTypeGroup renderTypes = hint != null ? context.getRenderType(hint) : RenderTypeGroup.EMPTY;
            ChunkRenderTypeSet blockRenderTypes = !renderTypes.isEmpty()
                    ? ChunkRenderTypeSet.of(renderTypes.block())
                    : ChunkRenderTypeSet.of(RenderType.cutout());
            List<RenderType> itemRenderTypes = !renderTypes.isEmpty()
                    ? List.of(renderTypes.entity())
                    : List.of(Sheets.cutoutBlockSheet());
            List<RenderType> fabulousItemRenderTypes = !renderTypes.isEmpty()
                    ? List.of(renderTypes.entityFabulous())
                    : List.of(Sheets.cutoutBlockSheet());

            return new Baked(
                    quads,
                    sprites[0],
                    context.useAmbientOcclusion(),
                    context.isGui3d(),
                    context.useBlockLight(),
                    context.getTransforms(),
                    overrides,
                    blockRenderTypes,
                    itemRenderTypes,
                    fabulousItemRenderTypes
            );
        }
    }

    private static final class Baked implements IDynamicBakedModel {
        private final List<BakedQuad>[][] quads;
        private final TextureAtlasSprite particleSprite;
        private final boolean ambientOcclusion;
        private final boolean gui3d;
        private final boolean usesBlockLight;
        private final ItemTransforms transforms;
        private final ItemOverrides overrides;
        private final ChunkRenderTypeSet blockRenderTypes;
        private final List<RenderType> itemRenderTypes;
        private final List<RenderType> fabulousItemRenderTypes;

        private Baked(
                List<BakedQuad>[][] quads,
                TextureAtlasSprite particleSprite,
                boolean ambientOcclusion,
                boolean gui3d,
                boolean usesBlockLight,
                ItemTransforms transforms,
                ItemOverrides overrides,
                ChunkRenderTypeSet blockRenderTypes,
                List<RenderType> itemRenderTypes,
                List<RenderType> fabulousItemRenderTypes
        ) {
            this.quads = quads;
            this.particleSprite = particleSprite;
            this.ambientOcclusion = ambientOcclusion;
            this.gui3d = gui3d;
            this.usesBlockLight = usesBlockLight;
            this.transforms = transforms;
            this.overrides = overrides;
            this.blockRenderTypes = blockRenderTypes;
            this.itemRenderTypes = itemRenderTypes;
            this.fabulousItemRenderTypes = fabulousItemRenderTypes;
        }

        @Override
        public ModelData getModelData(
                BlockAndTintGetter level,
                BlockPos pos,
                BlockState state,
                ModelData modelData
        ) {
            int[] tiles = new int[Direction.values().length];
            for (Direction dir : Direction.values()) {
                tiles[dir.get3DDataValue()] = BorosilicateTankCtm.computeTileIndex(level, pos, state, dir);
            }
            return modelData.derive().with(CTM_TILES, tiles).build();
        }

        @Override
        public List<BakedQuad> getQuads(
                @Nullable BlockState state,
                @Nullable Direction side,
                RandomSource rand,
                ModelData extraData,
                @Nullable RenderType renderType
        ) {
            if (side == null) {
                return List.of();
            }
            if (state != null && renderType != null && !blockRenderTypes.contains(renderType)) {
                return List.of();
            }
            int[] tiles = extraData.get(CTM_TILES);
            int tile = (tiles != null && tiles.length == Direction.values().length)
                    ? tiles[side.get3DDataValue()]
                    : 0;
            if (tile < 0 || tile >= BorosilicateTankCtm.TILE_COUNT) {
                tile = 0;
            }
            return quads[side.get3DDataValue()][tile];
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
            return blockRenderTypes;
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
            return fabulous ? fabulousItemRenderTypes : itemRenderTypes;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return ambientOcclusion;
        }

        @Override
        public boolean isGui3d() {
            return gui3d;
        }

        @Override
        public boolean usesBlockLight() {
            return usesBlockLight;
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return particleSprite;
        }

        @Override
        public TextureAtlasSprite getParticleIcon(ModelData data) {
            return particleSprite;
        }

        @Override
        public ItemTransforms getTransforms() {
            return transforms;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }
}
