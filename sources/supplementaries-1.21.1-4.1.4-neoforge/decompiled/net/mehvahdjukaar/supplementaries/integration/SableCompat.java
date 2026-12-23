package net.mehvahdjukaar.supplementaries.integration;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public class SableCompat {
   public static Vec3 projectOutOfSubLevel(Level level, Vec3 pos) {
      return SableCompanion.INSTANCE.projectOutOfSubLevel(level, pos);
   }

   public static SableCompat.SubLevelTransform subLevelsBetween(BlockEntity blockEntity, Entity entity) {
      SableCompanion sable = SableCompanion.INSTANCE;
      return new SableCompat.SubLevelTransform(sable.getContaining(blockEntity), sable.getContaining(entity));
   }

   public static SableCompat.SubLevelTransform subLevelsBetween(Level level, BlockPos blockPos, Entity entity) {
      SableCompanion sable = SableCompanion.INSTANCE;
      return new SableCompat.SubLevelTransform(sable.getContaining(level, blockPos), sable.getContaining(entity));
   }

   public static final class SubLevelTransform {
      @Nullable
      private final SubLevelAccess blockSubLevel;
      @Nullable
      private final SubLevelAccess entitySubLevel;
      private final boolean sameSpace;

      private SubLevelTransform(@Nullable SubLevelAccess blockSubLevel, @Nullable SubLevelAccess entitySubLevel) {
         this.blockSubLevel = blockSubLevel;
         this.entitySubLevel = entitySubLevel;
         this.sameSpace = blockSubLevel == entitySubLevel
            || blockSubLevel != null && entitySubLevel != null && blockSubLevel.getUniqueId().equals(entitySubLevel.getUniqueId());
      }

      public AABB entityBoxToBlockSpace(AABB entityBox) {
         if (this.sameSpace) {
            return entityBox;
         }

         BoundingBox3d box = new BoundingBox3d(entityBox);
         if (this.entitySubLevel != null) {
            box.transform(this.entitySubLevel.logicalPose());
         }

         if (this.blockSubLevel != null) {
            box.transformInverse(this.blockSubLevel.logicalPose());
         }

         return new AABB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
      }

      public Vec3 entityPointToBlockSpace(Vec3 point) {
         if (this.sameSpace) {
            return point;
         }

         Vector3d p = new Vector3d(point.x, point.y, point.z);
         if (this.entitySubLevel != null) {
            this.entitySubLevel.logicalPose().transformPosition(p);
         }

         if (this.blockSubLevel != null) {
            this.blockSubLevel.logicalPose().transformPositionInverse(p);
         }

         return new Vec3(p.x, p.y, p.z);
      }

      public Vec3 directionToEntitySpace(Vec3 direction) {
         if (this.sameSpace) {
            return direction;
         }

         Vector3d dir = new Vector3d(direction.x, direction.y, direction.z);
         if (this.blockSubLevel != null) {
            this.blockSubLevel.logicalPose().transformNormal(dir);
         }

         if (this.entitySubLevel != null) {
            this.entitySubLevel.logicalPose().transformNormalInverse(dir);
         }

         return new Vec3(dir.x, dir.y, dir.z);
      }
   }
}
