package net.conczin.immersive_furniture.client.model;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.utils.CachedSupplier;
import net.conczin.immersive_furniture.utils.ScopedLock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public class FurnitureModelBaker {
   private static final FurnitureModelBaker.ModelBakerImpl modelBaker = new FurnitureModelBaker.ModelBakerImpl();
   private static final RandomSource random = RandomSource.create();
   private static final Object scratchBakeLock = new Object();
   private static FurnitureModelBaker.ScratchBake pendingScratchBake;
   private static String runningScratchHash;

   private static CompositeBakedModel bakeModel(DynamicAtlas atlas, CompositeBlockModel model, int yRot, int state) {
      Map<RenderType, BakedModel> bakedModels = new LinkedHashMap<>();

      for (RenderType type : model.models.get(state).keySet()) {
         bakedModels.put(type, bakeModel(atlas, model, type, yRot, state));
      }

      return new CompositeBakedModel(bakedModels);
   }

   private static BakedModel bakeModel(DynamicAtlas atlas, CompositeBlockModel model, RenderType type, int yRot, int state) {
      BakedModel bake = model.models
         .get(state)
         .get(type)
         .bake(
            modelBaker,
            material -> atlas != DynamicAtlas.BAKED && material.texture().getNamespace().equals("immersive_furniture") ? atlas.sprite : material.sprite(),
            BlockModelRotation.by(0, yRot)
         );

      for (BakedQuad quad : bake.getQuads(null, null, random)) {
         int[] vertices = quad.getVertices();

         for (int i = 0; i < vertices.length; i += 8) {
            FurnitureData.Element element = model.getElement(quad.getTintIndex());
            vertices[i + 3] = element.color;
            vertices[i + 6] = element.emission << 20 | element.emission << 4;
         }
      }

      return bake;
   }

   public static CompositeBakedModel getAsyncModel(FurnitureData data, DynamicAtlas atlas, int state) {
      String hash = data.getHash();
      if (atlas.knownFurniture.containsKey(hash)) {
         if (!atlas.bakeLock.tryLock()) {
            FurnitureModelBaker.CachedBakedModelSet cached = atlas.knownFurniture.get(hash);
            return cached != null && atlas.isUploaded(cached.stateId) ? cached.get(0, state) : null;
         }

         try {
            FurnitureModelBaker.CachedBakedModelSet cached = atlas.knownFurniture.get(hash);
            if (cached != null) {
               atlas.uploadIfDirty();
               return cached.get(0, state);
            }
         } finally {
            atlas.bakeLock.unlock();
         }
      }

      if (atlas == DynamicAtlas.SCRATCH) {
         requestScratchBake(data, hash, state);
      } else if (atlas.asyncRequestedFurniture.add(hash)) {
         Common.EXECUTOR.execute(() -> {
            try {
               getModel(data, hash, atlas, 0, state, false);
            } finally {
               atlas.asyncRequestedFurniture.remove(hash);
            }
         });
      }

      return null;
   }

   private static void requestScratchBake(FurnitureData data, String hash, int state) {
      synchronized (scratchBakeLock) {
         if (!hash.equals(runningScratchHash) && (pendingScratchBake == null || !hash.equals(pendingScratchBake.hash()))) {
            pendingScratchBake = new FurnitureModelBaker.ScratchBake(data, hash, state);
            scratchBakeLock.notify();
         }
      }
   }

   private static void runScratchBakeWorker() {
      while (true) {
         FurnitureModelBaker.ScratchBake bake;
         synchronized (scratchBakeLock) {
            while (pendingScratchBake == null) {
               try {
                  scratchBakeLock.wait();
               } catch (InterruptedException var19) {
               }
            }

            bake = pendingScratchBake;
            pendingScratchBake = null;
            runningScratchHash = bake.hash();
         }

         try {
            getModel(bake.data(), bake.hash(), DynamicAtlas.SCRATCH, 0, bake.state(), false);
         } catch (RuntimeException exception) {
            Common.logger.error("Failed to bake scratch model", exception);
         } finally {
            synchronized (scratchBakeLock) {
               if (bake.hash().equals(runningScratchHash)) {
                  runningScratchHash = null;
               }
            }
         }
      }
   }

   public static CompositeBakedModel getModel(FurnitureData data, DynamicAtlas atlas) {
      return getModel(data, data.getHash(), atlas, 0, 0, true);
   }

   public static CompositeBakedModel getModel(FurnitureData data, String hash, DynamicAtlas atlas, int yRot, int state, boolean force) {
      try (ScopedLock.Guard ignored = atlas.bakeLock.acquire()) {
         FurnitureModelBaker.CachedBakedModelSet cachedBakedModelSet = atlas.knownFurniture.get(hash);
         boolean exist = cachedBakedModelSet != null;
         if (!force && !exist && atlas.isFull()) {
            return null;
         }

         if (exist) {
            atlas.uploadIfDirty();
            return cachedBakedModelSet.get(yRot, state);
         }

         float previousUsage = atlas.getUsage();
         CompositeBlockModel model = FurnitureModelFactory.getModel(data, atlas);
         atlas.uploadIfDirty();
         FurnitureModelBaker.CachedBakedModelSet modelSet = new FurnitureModelBaker.CachedBakedModelSet(atlas, model);
         if (hash.equals(data.computeHash())) {
            atlas.knownFurniture.put(hash, modelSet);
         }

         if (!force && (atlas.isFull() || !(atlas.getUsage() >= previousUsage))) {
            atlas.knownFurniture.remove(hash);
            return null;
         } else {
            return modelSet.get(yRot, state);
         }
      }
   }

   static {
      Thread worker = new Thread(FurnitureModelBaker::runScratchBakeWorker, "Immersive Furniture scratch model baker");
      worker.setDaemon(true);
      worker.setPriority(1);
      worker.start();
   }

   public static class CachedBakedModelSet {
      private static final Supplier<CompositeBakedModel> EMPTY = () -> new CompositeBakedModel(Map.of());
      public final Map<Integer, Supplier<CompositeBakedModel>> variations = new HashMap<>();
      public final int stateId;

      public CachedBakedModelSet(DynamicAtlas atlas, CompositeBlockModel model) {
         this.stateId = atlas.getLastStateId();

         for (int rot = 0; rot < 360; rot += 90) {
            for (Integer state : model.models.keySet()) {
               int finalRot = rot;
               this.variations.put(rot + state, new CachedSupplier<>(() -> FurnitureModelBaker.bakeModel(atlas, model, finalRot, state)));
            }
         }
      }

      public CompositeBakedModel get(int yRot, int state) {
         return this.variations.getOrDefault(yRot + state, this.variations.getOrDefault(yRot, EMPTY)).get();
      }
   }

   static class ModelBakerImpl implements ModelBaker {
      public UnbakedModel getModel(ResourceLocation location) {
         return null;
      }

      public BakedModel bake(ResourceLocation location, ModelState transform) {
         return null;
      }

      public BakedModel bake(ResourceLocation var1, ModelState var2, Function<Material, TextureAtlasSprite> var3) {
         return null;
      }

      public Function<Material, TextureAtlasSprite> getModelTextureGetter() {
         return null;
      }

      public UnbakedModel getTopLevelModel(ModelResourceLocation location) {
         return null;
      }

      public BakedModel bakeUncached(UnbakedModel model, ModelState state, Function<Material, TextureAtlasSprite> sprites) {
         return null;
      }
   }

   private record ScratchBake(FurnitureData data, String hash, int state) {
   }
}
