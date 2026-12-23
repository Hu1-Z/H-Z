package net.conczin.immersive_furniture.client.model;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import net.conczin.immersive_furniture.Client;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.utils.ScopedLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;

public class DynamicAtlas extends DynamicTexture {
   public static final DynamicAtlas BAKED = new DynamicAtlas(Client.getBakedAtlasSize(), "baked");
   public static DynamicAtlas ENTITY = new DynamicAtlas(Config.getInstance().getEntityAtlasSize(), "entity");
   public static DynamicAtlas SCRATCH = new DynamicAtlas(Config.getInstance().getScratchAtlasSize(), "scratch");
   public final ScopedLock bakeLock = new ScopedLock();
   int lastStateId;
   int uploadedStateId;
   boolean full;
   int allocated;
   int size;
   ResourceLocation location;
   List<DynamicAtlas.Quad> quads = new LinkedList<>();
   public Map<String, FurnitureModelBaker.CachedBakedModelSet> knownFurniture = new ConcurrentHashMap<>();
   public Set<String> asyncRequestedFurniture = new ConcurrentSkipListSet<>();
   public final TextureAtlasSpriteAccessor sprite;
   private boolean dirty = false;

   public DynamicAtlas(int size, String name) {
      super(Math.min(size, Client.getMaxAtlasSize()), Math.min(size, Client.getMaxAtlasSize()), false);
      this.size = Objects.requireNonNull(this.getPixels()).getWidth();
      this.location = Common.locate("immersive_furniture_atlas/" + name);
      Minecraft.getInstance().getTextureManager().register(this.location, this);
      SpriteContents contents = new SpriteContents(
         this.location, new FrameSize(this.size, this.size), Objects.requireNonNull(this.getPixels()), ResourceMetadata.EMPTY
      );
      this.sprite = new TextureAtlasSpriteAccessor(this.location, contents, this.size, this.size, 0, 0);
      this.clear();
   }

   public static void boostrap() {
   }

   public static void resizeEntity(int size) {
      ENTITY = new DynamicAtlas(size, "entity");
   }

   public static boolean tryResizeScratch(int size) {
      DynamicAtlas atlas = SCRATCH;
      if (!atlas.bakeLock.tryLock()) {
         return false;
      }

      try {
         SCRATCH = new DynamicAtlas(size, "scratch");
         return true;
      } finally {
         atlas.bakeLock.unlock();
      }
   }

   public DynamicAtlas.Quad allocate(int w, int h) {
      try (ScopedLock.Guard ignored = this.bakeLock.acquire()) {
         DynamicAtlas.Quad best = this.getBestQuad(w, h);
         if (best != null) {
            this.quads.remove(best);
            int dw = best.w - w;
            int dh = best.h - h;
            if (dw > dh) {
               if (dw > 0) {
                  this.quads.add(new DynamicAtlas.Quad(best.x + w, best.y, dw, best.h));
               }

               if (dh > 0) {
                  this.quads.add(new DynamicAtlas.Quad(best.x, best.y + h, w, dh));
               }
            } else {
               if (dw > 0) {
                  this.quads.add(new DynamicAtlas.Quad(best.x + w, best.y, dw, h));
               }

               if (dh > 0) {
                  this.quads.add(new DynamicAtlas.Quad(best.x, best.y + h, best.w, dh));
               }
            }

            this.allocated += w * h;
            return new DynamicAtlas.Quad(best.x, best.y, w, h);
         } else {
            this.full = true;
            return new DynamicAtlas.Quad(0, 0, 0, 0);
         }
      }
   }

   private DynamicAtlas.Quad getBestQuad(int w, int h) {
      DynamicAtlas.Quad best = null;
      int bestLoss = Integer.MAX_VALUE;

      for (DynamicAtlas.Quad quad : this.quads) {
         if (quad.w >= w && quad.h >= h) {
            int waste = quad.w * quad.h - w * h;
            float aspect = (float)Math.max(quad.w, quad.h) / Math.min(quad.w, quad.h);
            int loss = (int)(waste * aspect);
            if (loss < bestLoss) {
               best = quad;
               bestLoss = loss;
            }
         }
      }

      return best;
   }

   public void clear() {
      try (ScopedLock.Guard ignored = this.bakeLock.acquire()) {
         this.quads.clear();
         this.quads.add(new DynamicAtlas.Quad(0, 0, this.size, this.size));
         this.allocated = 0;
         this.full = false;
         this.knownFurniture.clear();
         this.asyncRequestedFurniture.clear();
      }
   }

   public boolean isFull() {
      return this.full;
   }

   public float getUsage() {
      return (float)this.allocated / (this.size * this.size);
   }

   public ResourceLocation getLocation() {
      return this.location;
   }

   public int getSize() {
      return this.size;
   }

   public void setDirty() {
      this.dirty = true;
      this.lastStateId++;
   }

   public void uploadIfDirty() {
      if (this.dirty && RenderSystem.isOnRenderThreadOrInit()) {
         this.upload();
         this.dirty = false;
         this.uploadedStateId = this.lastStateId;
      }
   }

   public int getLastStateId() {
      return this.lastStateId;
   }

   public boolean isUploaded(int stateId) {
      return stateId <= this.uploadedStateId;
   }

   public record Quad(int x, int y, int w, int h) {
   }
}
