package com.moulberry.axiom.utils;

import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2489;
import net.minecraft.class_2494;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

public class EntityDataUtils {
   public static class_2487 saveWithoutId(class_1297 entity) {
      return entity.method_5647(new class_2487());
   }

   @Nullable
   public static class_2487 saveRoot(class_1297 entity) {
      class_2487 tag = new class_2487();
      return entity.method_5662(tag) ? tag : null;
   }

   @Nullable
   public static class_2487 saveAsPassenger(class_1297 entity) {
      class_2487 tag = new class_2487();
      return entity.method_5786(tag) ? tag : null;
   }

   public static void load(class_1297 entity, class_2487 compoundTag) {
      entity.method_5651(compoundTag);
   }

   @Nullable
   public static class_243 getEntityPosition(class_2487 entity) {
      if (entity.method_10545("TileX") && entity.method_10545("TileY") && entity.method_10545("TileZ")) {
         int tileX = VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileX", 0);
         int tileY = VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileY", 0);
         int tileZ = VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileZ", 0);
         return new class_243(tileX + 0.5, tileY + 0.5, tileZ + 0.5);
      }

      if (entity.method_10545("Pos")) {
         class_2499 listTag = NbtHelper.getList(entity, "Pos", 6);
         if (listTag.size() == 3) {
            return new class_243(
               VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 0, 0.0),
               VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 1, 0.0),
               VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 2, 0.0)
            );
         }
      }

      return null;
   }

   public static void setEntityPosition(class_2487 entity, class_243 vec3) {
      if (entity.method_10545("TileX") && entity.method_10545("TileY") && entity.method_10545("TileZ")) {
         entity.method_10569("TileX", (int)Math.floor(vec3.field_1352));
         entity.method_10569("TileY", (int)Math.floor(vec3.field_1351));
         entity.method_10569("TileZ", (int)Math.floor(vec3.field_1350));
      } else {
         class_2499 position = new class_2499();
         position.add(class_2489.method_23241(vec3.field_1352));
         position.add(class_2489.method_23241(vec3.field_1351));
         position.add(class_2489.method_23241(vec3.field_1350));
         entity.method_10566("Pos", position);
      }
   }

   public static boolean cloneEntity(
      UUID newUuid,
      class_2487 entity,
      class_243 translation,
      IntMatrix rotationMatrix,
      List<AxiomServerboundSpawnEntity.SpawnEntry> spawnEntries,
      List<AxiomServerboundManipulateEntity.ManipulateEntry> manipulateEntries,
      List<UUID> allUuids
   ) {
      class_243 position = getEntityPosition(entity);
      if (position == null) {
         return false;
      }

      double x = position.field_1352 - 0.5;
      double y = position.field_1351 - 0.5;
      double z = position.field_1350 - 0.5;
      Vector2f rotation = getEntityRotation(entity);
      float yaw = rotation == null ? 0.0F : rotation.x;
      float pitch = rotation == null ? 0.0F : rotation.y;
      if (rotationMatrix != null && !rotationMatrix.isIdentity()) {
         double nx = rotationMatrix.transformDoubleX(x, y, z);
         double ny = rotationMatrix.transformDoubleY(x, y, z);
         double nz = rotationMatrix.transformDoubleZ(x, y, z);
         position = new class_243(nx + translation.field_1352 + 0.5, ny + translation.field_1351 + 0.5, nz + translation.field_1350 + 0.5);
         double pitchRadians = Math.toRadians(pitch);
         double yawRadians = Math.toRadians(-yaw);
         double cosYaw = Math.cos(yawRadians);
         double sinYaw = Math.sin(yawRadians);
         double cosPitch = Math.cos(pitchRadians);
         double sinPitch = Math.sin(pitchRadians);
         class_243 viewVector = new class_243(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
         double viewX = rotationMatrix.transformDoubleX(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
         double viewY = rotationMatrix.transformDoubleY(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
         double viewZ = rotationMatrix.transformDoubleZ(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
         double viewXZ = Math.sqrt(viewX * viewX + viewZ * viewZ);
         pitch = class_3532.method_15393((float)(-(class_3532.method_15349(viewY, viewXZ) * 180.0F / (float)Math.PI)));
         yaw = class_3532.method_15393((float)(class_3532.method_15349(viewZ, viewX) * 180.0F / (float)Math.PI) - 90.0F);
         pitch = Math.round(pitch * 256.0F) / 256.0F;
         yaw = Math.round(yaw * 256.0F) / 256.0F;
      } else {
         position = new class_243(x + translation.field_1352 + 0.5, y + translation.field_1351 + 0.5, z + translation.field_1350 + 0.5);
      }

      List<UUID> childrenUuids = new ArrayList<>();

      for (class_2487 child : splitChildren(entity)) {
         UUID childUuid = UUID.randomUUID();
         if (cloneEntity(childUuid, child, translation, rotationMatrix, spawnEntries, manipulateEntries, allUuids)) {
            childrenUuids.add(childUuid);
         }
      }

      spawnEntries.add(new AxiomServerboundSpawnEntity.SpawnEntry(newUuid, position, yaw, pitch, null, entity));
      if (!childrenUuids.isEmpty()) {
         manipulateEntries.add(
            new AxiomServerboundManipulateEntity.ManipulateEntry(newUuid, AxiomServerboundManipulateEntity.PassengerManipulation.ADD_LIST, childrenUuids)
         );
      }

      allUuids.add(newUuid);
      return true;
   }

   public static void applyMatrixToEntity(class_2487 entity, IntMatrix matrix) {
      if (matrix != null && !matrix.isIdentity()) {
         class_243 position = getEntityPosition(entity);
         if (position != null) {
            double x = position.field_1352 - 0.5;
            double y = position.field_1351 - 0.5;
            double z = position.field_1350 - 0.5;
            Vector2f rotation = getEntityRotation(entity);
            float yaw = rotation == null ? 0.0F : rotation.x;
            float pitch = rotation == null ? 0.0F : rotation.y;
            double nx = matrix.transformDoubleX(x, y, z);
            double ny = matrix.transformDoubleY(x, y, z);
            double nz = matrix.transformDoubleZ(x, y, z);
            position = new class_243(nx + 0.5, ny + 0.5, nz + 0.5);
            double pitchRadians = Math.toRadians(pitch);
            double yawRadians = Math.toRadians(-yaw);
            double cosYaw = Math.cos(yawRadians);
            double sinYaw = Math.sin(yawRadians);
            double cosPitch = Math.cos(pitchRadians);
            double sinPitch = Math.sin(pitchRadians);
            class_243 viewVector = new class_243(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
            double viewX = matrix.transformDoubleX(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
            double viewY = matrix.transformDoubleY(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
            double viewZ = matrix.transformDoubleZ(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
            double viewXZ = Math.sqrt(viewX * viewX + viewZ * viewZ);
            pitch = class_3532.method_15393((float)(-(class_3532.method_15349(viewY, viewXZ) * 180.0F / (float)Math.PI)));
            yaw = class_3532.method_15393((float)(class_3532.method_15349(viewZ, viewX) * 180.0F / (float)Math.PI) - 90.0F);
            pitch = Math.round(pitch * 256.0F) / 256.0F;
            yaw = Math.round(yaw * 256.0F) / 256.0F;
            setEntityPosition(entity, position);
            setEntityRotation(entity, new Vector2f(yaw, pitch));

            for (class_2487 child : getChildren(entity)) {
               applyMatrixToEntity(child, matrix);
            }
         }
      }
   }

   public static List<class_2487> splitChildren(class_2487 entity) {
      if (entity.method_10545("Passengers")) {
         class_2499 listTag = NbtHelper.getList(entity, "Passengers", 10);
         if (!listTag.isEmpty()) {
            List<class_2487> children = new ArrayList<>();

            for (class_2520 tag : listTag) {
               children.add((class_2487)tag);
            }

            entity.method_10551("Passengers");
            return children;
         }
      }

      return List.of();
   }

   public static List<class_2487> getChildren(class_2487 entity) {
      if (entity.method_10545("Passengers")) {
         class_2499 listTag = NbtHelper.getList(entity, "Passengers", 10);
         if (!listTag.isEmpty()) {
            List<class_2487> children = new ArrayList<>();

            for (class_2520 tag : listTag) {
               children.add((class_2487)tag);
            }

            return children;
         }
      }

      return List.of();
   }

   @Nullable
   public static Vector2f getEntityRotation(class_2487 entity) {
      if (entity.method_10545("Rotation")) {
         class_2499 listTag = NbtHelper.getList(entity, "Rotation", 5);
         if (listTag.size() == 2) {
            return new Vector2f(VersionUtilsNbt.helperListTagGetFloatOr(listTag, 0, 0.0F), VersionUtilsNbt.helperListTagGetFloatOr(listTag, 1, 0.0F));
         }
      }

      return null;
   }

   public static void setEntityRotation(class_2487 entity, Vector2f vector2f) {
      class_2499 rotation = new class_2499();
      rotation.add(class_2494.method_23244(vector2f.x));
      rotation.add(class_2494.method_23244(vector2f.y));
      entity.method_10566("Rotation", rotation);
   }

   public static void offsetEntityRecursive(class_2487 entity, class_243 offset) {
      if (entity.method_10545("Pos")) {
         class_2499 listTag = NbtHelper.getList(entity, "Pos", 6);
         if (listTag.size() == 3) {
            listTag.method_10535(0, class_2489.method_23241(VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 0, 0.0) + offset.field_1352));
            listTag.method_10535(1, class_2489.method_23241(VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 1, 0.0) + offset.field_1351));
            listTag.method_10535(2, class_2489.method_23241(VersionUtilsNbt.helperListTagGetDoubleOr(listTag, 2, 0.0) + offset.field_1350));
         }
      }

      if (entity.method_10545("TileX")) {
         entity.method_10569("TileX", VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileX", 0) + (int)Math.round(offset.field_1352));
      }

      if (entity.method_10545("TileY")) {
         entity.method_10569("TileY", VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileY", 0) + (int)Math.round(offset.field_1351));
      }

      if (entity.method_10545("TileZ")) {
         entity.method_10569("TileZ", VersionUtilsNbt.helperCompoundTagGetIntOr(entity, "TileZ", 0) + (int)Math.round(offset.field_1350));
      }

      if (entity.method_10545("Passengers")) {
         for (class_2520 tag : NbtHelper.getList(entity, "Passengers", 10)) {
            offsetEntityRecursive((class_2487)tag, offset);
         }
      }
   }
}
