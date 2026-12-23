package net.geforcemods.securitycraft.entity.camera;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;

public class CameraViewAreaExtension {
   private static final Long2ObjectOpenHashMap<RenderSection> SECTIONS = new Long2ObjectOpenHashMap();
   private static SectionRenderDispatcher sectionRenderDispatcher;
   private static int minSectionY;
   private static int maxSectionY;

   private CameraViewAreaExtension() {
   }

   public static void allChanged(SectionRenderDispatcher newFactory, Level level) {
      sectionRenderDispatcher = newFactory;
      minSectionY = level.getMinSection();
      maxSectionY = level.getMaxSection();
   }

   public static RenderSection provideSection(long sectionPos) {
      return (RenderSection)SECTIONS.computeIfAbsent(sectionPos, CameraViewAreaExtension::createSection);
   }

   private static RenderSection createSection(long sectionPos) {
      BlockPos sectionOrigin = SectionPos.of(sectionPos).origin();
      return new RenderSection(sectionRenderDispatcher, 0, sectionOrigin.getX(), sectionOrigin.getY(), sectionOrigin.getZ());
   }

   public static void setDirty(int cx, int cy, int cz, boolean playerChanged) {
      RenderSection section = rawFetch(cx, cy, cz, false);
      if (section != null) {
         section.setDirty(playerChanged);
      }
   }

   public static void onChunkUnload(int sectionX, int sectionZ) {
      for (int sectionY = minSectionY; sectionY < maxSectionY; sectionY++) {
         long sectionPos = SectionPos.asLong(sectionX, sectionY, sectionZ);
         RenderSection section = (RenderSection)SECTIONS.get(sectionPos);
         if (section != null) {
            section.releaseBuffers();
            SECTIONS.remove(sectionPos);
         }
      }
   }

   public static RenderSection rawFetch(int cx, int cy, int cz, boolean generateNew) {
      if (cy >= minSectionY && cy < maxSectionY) {
         long sectionPos = SectionPos.asLong(cx, cy, cz);
         return generateNew ? provideSection(sectionPos) : (RenderSection)SECTIONS.get(sectionPos);
      } else {
         return null;
      }
   }

   public static void clear() {
      ObjectIterator var0 = SECTIONS.values().iterator();

      while (var0.hasNext()) {
         RenderSection section = (RenderSection)var0.next();
         section.releaseBuffers();
      }

      SECTIONS.clear();
   }

   public static int minSectionY() {
      return minSectionY;
   }

   public static int maxSectionY() {
      return maxSectionY;
   }
}
