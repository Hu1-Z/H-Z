package com.moulberry.axiom;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.annotation.AnnotationTool;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2741;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_3726;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_239.class_240;
import org.joml.Vector3d;

public class RayCaster {
   public static RayCaster.RaycastResult raycast(class_1937 level, class_243 from, class_243 direction, boolean includeSelection, boolean includeFluids) {
      return raycast(
         level,
         new Vector3d(from.field_1352, from.field_1351, from.field_1350),
         new Vector3d(direction.field_1352, direction.field_1351, direction.field_1350),
         includeSelection,
         includeFluids
      );
   }

   public static RayCaster.RaycastResult raycast(class_1937 level, Vector3d from, Vector3d direction, boolean includeSelection, boolean includeFluids) {
      return raycast(level, from, direction, includeSelection, includeFluids, true);
   }

   public static RayCaster.RaycastResult raycast(
      class_1937 level, class_243 from, class_243 direction, boolean includeSelection, boolean includeFluids, boolean includeNonSolid
   ) {
      return raycast(
         level,
         new Vector3d(from.field_1352, from.field_1351, from.field_1350),
         new Vector3d(direction.field_1352, direction.field_1351, direction.field_1350),
         includeSelection,
         includeFluids,
         includeNonSolid
      );
   }

   public static RayCaster.RaycastResult raycast(
      class_1937 level, Vector3d from, Vector3d direction, boolean includeSelection, boolean includeFluids, boolean includeNonSolid
   ) {
      if (Selection.getSelectionBuffer().isEmpty()) {
         includeSelection = false;
      }

      direction.normalize();
      if (from.y < level.method_31607()) {
         double yTarget = level.method_31607() + 0.01;
         if (direction.y <= 0.0) {
            return null;
         }

         double steps = (yTarget - from.y) / direction.y;
         from.x = from.x + direction.x * steps;
         from.y = yTarget;
         from.z = from.z + direction.z * steps;
      } else if (from.y >= level.method_31600() - 1 + 1) {
         double yTarget = level.method_31600() - 1 + 1 - 0.01;
         if (direction.y >= 0.0) {
            return null;
         }

         double steps = (yTarget - from.y) / direction.y;
         from.x = from.x + direction.x * steps;
         from.y = yTarget;
         from.z = from.z + direction.z * steps;
      }

      class_243 fromVec3 = new class_243(from.x, from.y, from.z);
      int mapX = (int)Math.floor(from.x);
      int mapY = (int)Math.floor(from.y);
      int mapZ = (int)Math.floor(from.z);
      double deltaDistX = Math.abs(1.0 / direction.x);
      double deltaDistY = Math.abs(1.0 / direction.y);
      double deltaDistZ = Math.abs(1.0 / direction.z);
      int stepX = direction.x < 0.0 ? -1 : 1;
      int stepY = direction.y < 0.0 ? -1 : 1;
      int stepZ = direction.z < 0.0 ? -1 : 1;
      double sideDistX = (direction.x > 0.0 ? 1.0 - from.x + mapX : from.x - mapX) * deltaDistX;
      double sideDistY = (direction.y > 0.0 ? 1.0 - from.y + mapY : from.y - mapY) * deltaDistY;
      double sideDistZ = (direction.z > 0.0 ? 1.0 - from.z + mapZ : from.z - mapZ) * deltaDistZ;
      if (Double.isNaN(sideDistX)) {
         sideDistX = Double.POSITIVE_INFINITY;
      }

      if (Double.isNaN(sideDistY)) {
         sideDistY = Double.POSITIVE_INFINITY;
      }

      if (Double.isNaN(sideDistZ)) {
         sideDistZ = Double.POSITIVE_INFINITY;
      }

      int oldChunkX = mapX >> 4;
      int oldChunkY = mapY >> 4;
      int oldChunkZ = mapZ >> 4;
      class_2818 chunk = (class_2818)level.method_8402(oldChunkX, oldChunkZ, class_2806.field_12803, false);
      if (chunk == null) {
         return null;
      }

      int sectionIndex = chunk.method_31603(oldChunkY);
      class_2826 section = chunk.method_38259(sectionIndex);
      class_2841<class_2680> container = section.method_12265();
      class_2339 mutableBlockPos = new class_2339();
      class_746 player = class_310.method_1551().field_1724;
      class_3726 collisionContext = player == null ? class_3726.method_16194() : class_3726.method_16195(player);
      class_2680 currentBlock = (class_2680)container.method_12321(mapX & 15, mapY & 15, mapZ & 15);
      boolean isInsideBlock = currentBlock.method_26216(class_2682.field_12294, class_2338.field_10980);
      Vector3d exitPosition = null;
      int limit = 0;

      while (limit++ < 3000) {
         if (sideDistZ < sideDistX && sideDistZ < sideDistY) {
            sideDistZ += deltaDistZ;
            mapZ += stepZ;
         } else if (sideDistX < sideDistY) {
            sideDistX += deltaDistX;
            mapX += stepX;
         } else {
            sideDistY += deltaDistY;
            mapY += stepY;
         }

         int newChunkX = mapX >> 4;
         int newChunkY = mapY >> 4;
         int newChunkZ = mapZ >> 4;
         boolean updateSection = newChunkY != oldChunkY;
         if (newChunkX != oldChunkX || newChunkZ != oldChunkZ) {
            oldChunkX = newChunkX;
            oldChunkZ = newChunkZ;
            chunk = (class_2818)level.method_8402(oldChunkX, oldChunkZ, class_2806.field_12803, false);
            if (chunk == null) {
               return null;
            }

            updateSection = true;
         }

         if (updateSection) {
            oldChunkY = newChunkY;
            if (oldChunkY < chunk.method_32891() || oldChunkY > chunk.method_31597() - 1) {
               return null;
            }

            sectionIndex = chunk.method_31603(oldChunkY);
            section = chunk.method_38259(sectionIndex);
            container = section.method_12265();
         }

         if (includeSelection && Selection.contains(mapX, mapY, mapZ)) {
            return new RayCaster.RaycastResult(
               new class_2338(mapX, mapY, mapZ), class_243.method_24953(new class_2338(mapX, mapY, mapZ)), class_2350.field_11036, true
            );
         }

         class_2680 blockState = (class_2680)container.method_12321(mapX & 15, mapY & 15, mapZ & 15);
         if (blockState.method_26215()) {
            isInsideBlock = false;
         } else {
            mutableBlockPos.method_10103(mapX, mapY, mapZ);
            class_243 toVec3 = fromVec3.method_1031(direction.x * (limit + 5), direction.y * (limit + 5), direction.z * (limit + 5));
            class_3965 result = null;
            boolean clipBlockShape = includeNonSolid || BlockHelper.hasCollision(blockState);
            if (!clipBlockShape
               && ToolManager.isToolActive()
               && ToolManager.getCurrentTool() instanceof AnnotationTool
               && blockState.method_28498(class_2741.field_12536)) {
               clipBlockShape = true;
            }

            if (clipBlockShape) {
               class_265 voxelShape = blockState.method_26172(level, mutableBlockPos, collisionContext);
               if (voxelShape != class_259.method_1073() && !voxelShape.method_1110()) {
                  result = class_238.method_1010(voxelShape.method_1090(), fromVec3, toVec3, mutableBlockPos);
                  if (result != null && isInsideBlock) {
                     class_243 enter = result.method_17784();
                     if (exitPosition != null && exitPosition.distanceSquared(enter.field_1352, enter.field_1351, enter.field_1350) > 0.00390625) {
                        isInsideBlock = false;
                     } else {
                        class_3965 reverseResult = class_238.method_1010(voxelShape.method_1090(), toVec3, fromVec3, mutableBlockPos);
                        if (reverseResult != null) {
                           class_243 exit = reverseResult.method_17784();
                           if (exitPosition == null) {
                              exitPosition = new Vector3d(exit.field_1352, exit.field_1351, exit.field_1350);
                           } else {
                              exitPosition.set(exit.field_1352, exit.field_1351, exit.field_1350);
                           }

                           result = null;
                        } else {
                           isInsideBlock = false;
                        }
                     }
                  }
               } else {
                  isInsideBlock = false;
               }
            }

            if (includeFluids) {
               class_3610 fluidState = blockState.method_26227();
               if (!fluidState.method_15769()) {
                  class_265 fluidVoxelShape = fluidState.method_17776(level, mutableBlockPos);
                  if (fluidVoxelShape != class_259.method_1073() && !fluidVoxelShape.method_1110()) {
                     isInsideBlock = false;
                     class_3965 fluidBlockHitResult = class_238.method_1010(fluidVoxelShape.method_1090(), fromVec3, toVec3, mutableBlockPos);
                     if (result == null || result.method_17783() != class_240.field_1332) {
                        result = fluidBlockHitResult;
                     } else if (fluidBlockHitResult != null && fluidBlockHitResult.method_17783() == class_240.field_1332) {
                        double blockDistance = fromVec3.method_1025(result.method_17784());
                        double fluidDistance = fromVec3.method_1025(fluidBlockHitResult.method_17784());
                        if (fluidDistance < blockDistance) {
                           result = fluidBlockHitResult;
                        }
                     }
                  }
               }
            }

            if (result != null && result.method_17783() == class_240.field_1332) {
               return new RayCaster.RaycastResult(result.method_17777(), result.method_17784(), result.method_17780(), false);
            }
         }
      }

      return null;
   }

   public static void ddaSkip(Vector3d from, Vector3d to, class_1937 level, boolean skipNonSolid, TriIntConsumer consumer) {
      if (from.y < level.method_31607()) {
         Vector3d direction = to.sub(from, new Vector3d()).normalize();
         double yTarget = level.method_31607() + 0.01;
         if (direction.y <= 0.0) {
            return;
         }

         double steps = (yTarget - from.y) / direction.y;
         from.x = from.x + direction.x * steps;
         from.y = yTarget;
         from.z = from.z + direction.z * steps;
      } else if (from.y >= level.method_31600() - 1 + 1) {
         Vector3d direction = to.sub(from, new Vector3d()).normalize();
         double yTarget = level.method_31600() - 1 + 1 - 0.01;
         if (direction.y >= 0.0) {
            return;
         }

         double steps = (yTarget - from.y) / direction.y;
         from.x = from.x + direction.x * steps;
         from.y = yTarget;
         from.z = from.z + direction.z * steps;
      }

      int fromMapX = (int)Math.floor(from.x);
      int fromMapY = (int)Math.floor(from.y);
      int fromMapZ = (int)Math.floor(from.z);
      int toMapX = (int)Math.floor(to.x);
      int toMapY = (int)Math.floor(to.y);
      int toMapZ = (int)Math.floor(to.z);
      if (toMapX != fromMapX || toMapY != fromMapY || toMapZ != fromMapZ) {
         Vector3d ray = to.sub(from, new Vector3d()).normalize();
         int mapX = fromMapX;
         int mapY = fromMapY;
         int mapZ = fromMapZ;
         double deltaDistX = Math.abs(1.0 / ray.x);
         double deltaDistY = Math.abs(1.0 / ray.y);
         double deltaDistZ = Math.abs(1.0 / ray.z);
         int stepX = ray.x() < 0.0 ? -1 : 1;
         int stepY = ray.y() < 0.0 ? -1 : 1;
         int stepZ = ray.z() < 0.0 ? -1 : 1;
         double sideDistX = (ray.x > 0.0 ? 1.0 - from.x + mapX : from.x - mapX) * deltaDistX;
         double sideDistY = (ray.y > 0.0 ? 1.0 - from.y + mapY : from.y - mapY) * deltaDistY;
         double sideDistZ = (ray.z > 0.0 ? 1.0 - from.z + mapZ : from.z - mapZ) * deltaDistZ;
         if (Double.isNaN(sideDistX)) {
            sideDistX = Double.POSITIVE_INFINITY;
         }

         if (Double.isNaN(sideDistY)) {
            sideDistY = Double.POSITIVE_INFINITY;
         }

         if (Double.isNaN(sideDistZ)) {
            sideDistZ = Double.POSITIVE_INFINITY;
         }

         int oldChunkX = mapX >> 4;
         int oldChunkY = mapY >> 4;
         int oldChunkZ = mapZ >> 4;
         class_2818 chunk = (class_2818)level.method_8402(oldChunkX, oldChunkZ, class_2806.field_12803, false);
         if (chunk != null) {
            int sectionIndex = chunk.method_31603(oldChunkY);
            class_2826 section = chunk.method_38259(sectionIndex);
            class_2841<class_2680> container = section.method_12265();
            class_2680 blockState = (class_2680)container.method_12321(mapX & 15, mapY & 15, mapZ & 15);
            if (BlockHelper.hasCollision(blockState) == skipNonSolid) {
               consumer.accept(mapX, mapY, mapZ);
            }

            while (true) {
               if (sideDistZ < sideDistX && sideDistZ < sideDistY) {
                  sideDistZ += deltaDistZ;
                  mapZ += stepZ;
               } else if (sideDistX < sideDistY) {
                  sideDistX += deltaDistX;
                  mapX += stepX;
               } else {
                  sideDistY += deltaDistY;
                  mapY += stepY;
               }

               if (mapX * stepX > toMapX * stepX || mapY * stepY > toMapY * stepY || mapZ * stepZ > toMapZ * stepZ) {
                  return;
               }

               int newChunkX = mapX >> 4;
               int newChunkY = mapY >> 4;
               int newChunkZ = mapZ >> 4;
               boolean updateSection = newChunkY != oldChunkY;
               if (newChunkX != oldChunkX || newChunkZ != oldChunkZ) {
                  oldChunkX = newChunkX;
                  oldChunkZ = newChunkZ;
                  chunk = (class_2818)level.method_8402(oldChunkX, oldChunkZ, class_2806.field_12803, false);
                  if (chunk == null) {
                     return;
                  }

                  updateSection = true;
               }

               if (updateSection) {
                  oldChunkY = newChunkY;
                  if (oldChunkY < chunk.method_32891() || oldChunkY > chunk.method_31597() - 1) {
                     return;
                  }

                  sectionIndex = chunk.method_31603(oldChunkY);
                  section = chunk.method_38259(sectionIndex);
                  container = section.method_12265();
               }

               blockState = (class_2680)container.method_12321(mapX & 15, mapY & 15, mapZ & 15);
               if (BlockHelper.hasCollision(blockState) == skipNonSolid) {
                  consumer.accept(mapX, mapY, mapZ);
               }
            }
         }
      }
   }

   public record RaycastResult(class_2338 blockPos, class_243 worldPos, class_2350 direction, boolean isSelection) {
      public RaycastResult {
         blockPos = blockPos.method_10062();
      }

      public class_243 getPositionWithinBlock() {
         double x = Math.max(this.blockPos.method_10263() + 0.01, Math.min(this.blockPos.method_10263() + 0.99, this.worldPos.field_1352));
         double y = Math.max(this.blockPos.method_10264() + 0.01, Math.min(this.blockPos.method_10264() + 0.99, this.worldPos.field_1351));
         double z = Math.max(this.blockPos.method_10260() + 0.01, Math.min(this.blockPos.method_10260() + 0.99, this.worldPos.field_1350));
         return new class_243(x, y, z);
      }

      public class_2338 getBlockPos() {
         return this.blockPos();
      }

      public class_2350 getDirection() {
         return this.direction();
      }

      public class_243 getLocation() {
         return this.worldPos();
      }
   }
}
