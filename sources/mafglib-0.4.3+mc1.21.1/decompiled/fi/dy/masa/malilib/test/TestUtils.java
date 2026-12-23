package fi.dy.masa.malilib.test;

import com.mojang.blaze3d.vertex.BufferBuilder;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.EntityUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class TestUtils {
   protected static Pair<BlockPos, BlockPos> getSpawnChunkCorners(BlockPos worldSpawn, int chunkRange, Level world) {
      int cx = worldSpawn.getX() >> 4;
      int cz = worldSpawn.getZ() >> 4;
      int minY = getMinY(world);
      int maxY = world != null ? world.getMaxBuildHeight() : 320;
      BlockPos pos1 = new BlockPos(cx - chunkRange << 4, minY, cz - chunkRange << 4);
      BlockPos pos2 = new BlockPos((cx + chunkRange << 4) + 15, maxY, (cz + chunkRange << 4) + 15);
      return Pair.of(pos1, pos2);
   }

   private static int getMinY(Level world) {
      Minecraft mc = Minecraft.getInstance();
      int minY;
      if (Minecraft.useShaderTransparency() && world != null && mc.player != null) {
         if (mc.player.blockPosition().getY() >= world.getSeaLevel()) {
            minY = world.getSeaLevel() - 2;
         } else {
            minY = world.getMinBuildHeight();
         }
      } else {
         minY = world != null ? world.getMinBuildHeight() : -64;
      }

      return minY;
   }

   public static List<AABB> calculateBoxes(BlockPos posStart, BlockPos posEnd) {
      Entity entity = EntityUtils.getCameraEntity();
      int boxMinX = Math.min(posStart.getX(), posEnd.getX());
      int boxMinZ = Math.min(posStart.getZ(), posEnd.getZ());
      int boxMaxX = Math.max(posStart.getX(), posEnd.getX());
      int boxMaxZ = Math.max(posStart.getZ(), posEnd.getZ());
      int centerX = (int)Math.floor(entity.getX());
      int centerZ = (int)Math.floor(entity.getZ());
      int maxDist = (Integer)Minecraft.getInstance().options.renderDistance().get() * 32;
      int rangeMinX = centerX - maxDist;
      int rangeMinZ = centerZ - maxDist;
      int rangeMaxX = centerX + maxDist;
      int rangeMaxZ = centerZ + maxDist;
      double minY = Math.min(posStart.getY(), posEnd.getY());
      double maxY = Math.max(posStart.getY(), posEnd.getY()) + 1;
      List<AABB> boxes = new ArrayList<>();
      if (rangeMinX <= boxMaxX && rangeMaxX >= boxMinX) {
         double minX = Math.max(boxMinX, rangeMinX);
         double maxX = Math.min(boxMaxX, rangeMaxX) + 1;
         if (rangeMinZ <= boxMinZ && rangeMaxZ >= boxMinZ) {
            double maxZ;
            double minZ = maxZ = boxMinZ;
            boxes.add(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
         }

         if (rangeMinZ <= boxMaxZ && rangeMaxZ >= boxMaxZ) {
            double maxZ;
            double minZ = maxZ = boxMaxZ + 1;
            boxes.add(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
         }
      }

      if (rangeMinZ <= boxMaxZ && rangeMaxZ >= boxMinZ) {
         double minZ = Math.max(boxMinZ, rangeMinZ);
         double maxZ = Math.min(boxMaxZ, rangeMaxZ) + 1;
         if (rangeMinX <= boxMinX && rangeMaxX >= boxMinX) {
            double maxX;
            double minX = maxX = boxMinX;
            boxes.add(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
         }

         if (rangeMinX <= boxMaxX && rangeMaxX >= boxMaxX) {
            double maxX;
            double minX = maxX = boxMaxX + 1;
            boxes.add(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
         }
      }

      return boxes;
   }

   public static void renderWallQuads(AABB box, Vec3 cameraPos, Color4f color, BufferBuilder bufferQuads) {
      double cx = cameraPos.x;
      double cy = cameraPos.y;
      double cz = cameraPos.z;
      bufferQuads.addVertex((float)(box.minX - cx), (float)(box.maxY - cy), (float)(box.minZ - cz)).setColor(color.r, color.g, color.b, color.a);
      bufferQuads.addVertex((float)(box.minX - cx), (float)(box.minY - cy), (float)(box.minZ - cz)).setColor(color.r, color.g, color.b, color.a);
      bufferQuads.addVertex((float)(box.maxX - cx), (float)(box.minY - cy), (float)(box.maxZ - cz)).setColor(color.r, color.g, color.b, color.a);
      bufferQuads.addVertex((float)(box.maxX - cx), (float)(box.maxY - cy), (float)(box.maxZ - cz)).setColor(color.r, color.g, color.b, color.a);
   }

   public static void renderWallOutlines(
      AABB box, double lineIntervalH, double lineIntervalV, boolean alignLinesToModulo, Vec3 cameraPos, Color4f color, BufferBuilder bufferLines
   ) {
      double cx = cameraPos.x;
      double cy = cameraPos.y;
      double cz = cameraPos.z;
      if (lineIntervalV > 0.0) {
         for (double lineY = alignLinesToModulo ? roundUp(box.minY, lineIntervalV) : box.minY; lineY <= box.maxY; lineY += lineIntervalV) {
            bufferLines.addVertex((float)(box.minX - cx), (float)(lineY - cy), (float)(box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
            bufferLines.addVertex((float)(box.maxX - cx), (float)(lineY - cy), (float)(box.maxZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
         }
      }

      if (lineIntervalH > 0.0) {
         if (box.minX == box.maxX) {
            for (double lineZ = alignLinesToModulo ? roundUp(box.minZ, lineIntervalH) : box.minZ; lineZ <= box.maxZ; lineZ += lineIntervalH) {
               bufferLines.addVertex((float)(box.minX - cx), (float)(box.minY - cy), (float)(lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
               bufferLines.addVertex((float)(box.minX - cx), (float)(box.maxY - cy), (float)(lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
            }
         } else if (box.minZ == box.maxZ) {
            for (double lineX = alignLinesToModulo ? roundUp(box.minX, lineIntervalH) : box.minX; lineX <= box.maxX; lineX += lineIntervalH) {
               bufferLines.addVertex((float)(lineX - cx), (float)(box.minY - cy), (float)(box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
               bufferLines.addVertex((float)(lineX - cx), (float)(box.maxY - cy), (float)(box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F);
            }
         }
      }
   }

   public static double roundUp(double value, double interval) {
      if (interval == 0.0) {
         return 0.0;
      }

      if (value == 0.0) {
         return interval;
      }

      if (value < 0.0) {
         interval *= -1.0;
      }

      double remainder = value % interval;
      return remainder == 0.0 ? value : value + interval - remainder;
   }
}
