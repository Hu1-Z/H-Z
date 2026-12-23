package signplates.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateLayers;
import signplates.PlateStyle;
import signplates.PlateTint;
import signplates.block.PlateBlock;
import signplates.block.PlateBlockEntity;

final class PlateBakedModel extends BakedModelWrapper<BakedModel> {
   private final Map<ModelResourceLocation, BakedModel> parts;
   private final Map<PlateBakedModel.Key, PlateBakedModel.Geometry> cache;
   private final Map<PlateAppearance, BakedModel> items;
   private final ItemOverrides overrides = new ItemOverrides() {
      public BakedModel resolve(BakedModel root, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
         PlateAppearance appearance = PlateStyle.appearance(stack);
         synchronized (PlateBakedModel.this.items) {
            return PlateBakedModel.this.items
               .computeIfAbsent(
                  appearance, a -> new PlateBakedModel.ItemModel(PlateBakedModel.this.originalModel, PlateBakedModel.this.geometry(a, 0, true).unculled())
               );
         }
      }
   };

   PlateBakedModel(BakedModel root, Map<ModelResourceLocation, BakedModel> parts, PlateBakedModel.Caches caches) {
      super(root);
      this.parts = parts;
      this.cache = caches.quads;
      this.items = caches.items;
   }

   static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("sign_plates", path);
   }

   static List<ResourceLocation> componentIds() {
      ArrayList<ResourceLocation> ids = new ArrayList<>();

      for (String context : List.of("block", "item")) {
         for (int i = 0; i < PlateLayers.FRAMES.size(); i++) {
            if (i > 0 && PlateLayers.frameAvailable(i)) {
               for (String variant : List.of("", "_glow")) {
                  ids.add(id(context + "/layers/frame_" + PlateLayers.FRAMES.get(i).id() + variant));
               }
            }
         }

         for (int i = 0; i < PlateLayers.BACKGROUNDS.size(); i++) {
            if (i > 0 && PlateLayers.backgroundAvailable(i)) {
               ids.add(id(context + "/layers/background_" + PlateLayers.BACKGROUNDS.get(i).id()));
            }
         }

         for (String symbol : PlateCatalog.SYMBOLS) {
            if (!symbol.equals("empty")) {
               for (String style : List.of("original", "tint", "glow")) {
                  ids.add(id(context + "/layers/" + symbol + "_" + style));
               }
            }
         }
      }

      return ids;
   }

   public ItemOverrides getOverrides() {
      return this.overrides;
   }

   public BakedModel applyTransform(ItemDisplayContext type, PoseStack pose, boolean left) {
      this.originalModel.applyTransform(type, pose, left);
      return this;
   }

   public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
      return List.of(this);
   }

   public boolean usesBlockLight() {
      return false;
   }

   public boolean isCustomRenderer() {
      return false;
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
      return ChunkRenderTypeSet.of(new RenderType[]{RenderType.cutout()});
   }

   public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType type) {
      return TriState.FALSE;
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
      return this.getQuads(state, side, random, ModelData.EMPTY, null);
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
      if (type != null && type != RenderType.cutout()) {
         return List.of();
      }

      PlateAppearance appearance = data.has(PlateBlockEntity.APPEARANCE) ? (PlateAppearance)data.get(PlateBlockEntity.APPEARANCE) : PlateAppearance.DEFAULT;
      byte var10000;
      if (state == null) {
         var10000 = 0;
      } else {
         switch ((AttachFace)state.getValue(PlateBlock.FACE)) {
            case FLOOR:
               var10000 = 0;
               break;
            case WALL:
               var10000 = 1;
               break;
            case CEILING:
               var10000 = 2;
               break;
            default:
               throw new MatchException(null, null);
         }
      }

      int face = var10000;
      if (state == null) {
         var10000 = 0;
      } else {
         switch ((Direction)state.getValue(PlateBlock.FACING)) {
            case EAST:
               var10000 = 1;
               break;
            case SOUTH:
               var10000 = 2;
               break;
            case WEST:
               var10000 = 3;
               break;
            default:
               var10000 = 0;
         }
      }

      int yaw = var10000;
      return this.geometry(appearance, face * 4 + yaw, false).side(side);
   }

   private PlateBakedModel.Geometry geometry(PlateAppearance a, int orientation, boolean item) {
      PlateBakedModel.Key key = new PlateBakedModel.Key(a, orientation, item);
      PlateBakedModel.Geometry found = this.cache.get(key);
      if (found != null) {
         return found;
      }

      ArrayList<BakedQuad> result = new ArrayList<>();
      String prefix = (item ? "item" : "block") + "/layers/";
      EnumMap<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
      if (a.background() > 0) {
         this.add(result, culled, prefix + "background_" + PlateLayers.BACKGROUNDS.get(a.background()).id(), orientation, 16777215, item);
      }

      if (a.frame() > 0) {
         this.add(result, culled, prefix + "frame_" + PlateLayers.FRAMES.get(a.frame()).id() + (a.glow() ? "_glow" : ""), orientation, 16777215, item);
      }

      if (a.symbol() > 0) {
         this.add(
            result,
            culled,
            prefix + PlateCatalog.SYMBOLS.get(a.symbol()) + "_" + (a.glow() ? "glow" : (a.tint() != PlateTint.NONE ? "tint" : "original")),
            orientation,
            a.glow() ? a.tint().getGlowTintColor() : a.tint().getTintColor(),
            item
         );
      }

      culled.replaceAll((direction, quads) -> List.copyOf(quads));
      PlateBakedModel.Geometry geometry = new PlateBakedModel.Geometry(List.copyOf(result), Map.copyOf(culled));
      this.cache.put(key, geometry);
      return geometry;
   }

   private void add(List<BakedQuad> output, Map<Direction, List<BakedQuad>> culled, String name, int orientation, int rgb, boolean item) {
      BakedModel model = this.parts.get(ModelResourceLocation.standalone(id(name)));
      if (model != null) {
         RandomSource random = RandomSource.create(0L);
         int face = orientation / 4;
         int yaw = (orientation % 4 + (face == 2 ? 2 : 0)) % 4;
         rotateQuads(model.getQuads(null, null, random, ModelData.EMPTY, null), output, face, yaw, rgb);

         for (Direction side : Direction.values()) {
            List<BakedQuad> quads = model.getQuads(null, side, random, ModelData.EMPTY, null);
            if (!quads.isEmpty()) {
               float[] normal = rotate(side.getStepX(), side.getStepY(), side.getStepZ(), face, yaw);
               Direction direction = Direction.getNearest(normal[0], normal[1], normal[2]);
               List<BakedQuad> target = item ? output : culled.computeIfAbsent(direction, d -> new ArrayList<>());
               rotateQuads(quads, target, face, yaw, rgb);
            }
         }
      }
   }

   private static void rotateQuads(List<BakedQuad> quads, List<BakedQuad> output, int face, int yaw, int rgb) {
      for (BakedQuad quad : quads) {
         int[] vertices = (int[])quad.getVertices().clone();
         int stride = vertices.length / 4;
         float[] normal = rotate(quad.getDirection().getStepX(), quad.getDirection().getStepY(), quad.getDirection().getStepZ(), face, yaw);
         Direction direction = Direction.getNearest(normal[0], normal[1], normal[2]);

         for (int v = 0; v < 4; v++) {
            int index = v * stride;
            float[] point = rotate(
               Float.intBitsToFloat(vertices[index]) - 0.5F,
               Float.intBitsToFloat(vertices[index + 1]) - 0.5F,
               Float.intBitsToFloat(vertices[index + 2]) - 0.5F,
               face,
               yaw
            );

            for (int axis = 0; axis < 3; axis++) {
               vertices[index + axis] = Float.floatToRawIntBits(point[axis] + 0.5F);
            }

            if (quad.isTinted()) {
               int old = vertices[index + 3];
               int r = (old & 0xFF) * (rgb >> 16 & 0xFF) / 255;
               int g = (old >> 8 & 0xFF) * (rgb >> 8 & 0xFF) / 255;
               int b = (old >> 16 & 0xFF) * (rgb & 0xFF) / 255;
               vertices[index + 3] = old & 0xFF000000 | r | g << 8 | b << 16;
            }

            if (stride >= 8) {
               vertices[index + 7] = vertices[index + 7] & 0xFF000000
                  | direction.getStepX() * 127 & 0xFF
                  | (direction.getStepY() * 127 & 0xFF) << 8
                  | (direction.getStepZ() * 127 & 0xFF) << 16;
            }
         }

         output.add(new BakedQuad(vertices, -1, direction, quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
      }
   }

   static float[] rotate(float x, float y, float z, int pitch, int yaw) {
      for (int i = 0; i < pitch; i++) {
         float old = y;
         y = z;
         z = -old;
      }

      for (int i = 0; i < yaw; i++) {
         float old = x;
         x = -z;
         z = old;
      }

      return new float[]{x, y, z};
   }

   static final class Caches {
      final Map<PlateBakedModel.Key, PlateBakedModel.Geometry> quads = Collections.synchronizedMap(
         new LinkedHashMap<PlateBakedModel.Key, PlateBakedModel.Geometry>(64, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Entry<PlateBakedModel.Key, PlateBakedModel.Geometry> entry) {
               return this.size() > 2048;
            }
         }
      );
      final Map<PlateAppearance, BakedModel> items = Collections.synchronizedMap(new LinkedHashMap<PlateAppearance, BakedModel>(32, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<PlateAppearance, BakedModel> entry) {
            return this.size() > 512;
         }
      });
   }

   private record Geometry(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled) {
      List<BakedQuad> side(Direction side) {
         return side == null ? this.unculled : this.culled.getOrDefault(side, List.of());
      }
   }

   private static final class ItemModel extends BakedModelWrapper<BakedModel> {
      private final List<BakedQuad> quads;

      ItemModel(BakedModel root, List<BakedQuad> quads) {
         super(root);
         this.quads = quads;
      }

      public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
         return side == null ? this.quads : List.of();
      }

      public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
         return side == null ? this.quads : List.of();
      }

      public ItemOverrides getOverrides() {
         return ItemOverrides.EMPTY;
      }

      public boolean usesBlockLight() {
         return false;
      }

      public boolean isCustomRenderer() {
         return false;
      }

      public BakedModel applyTransform(ItemDisplayContext type, PoseStack pose, boolean left) {
         this.originalModel.applyTransform(type, pose, left);
         return this;
      }

      public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
         return List.of(this);
      }

      public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
         return List.of(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
      }
   }

   private record Key(PlateAppearance appearance, int orientation, boolean item) {
   }
}
