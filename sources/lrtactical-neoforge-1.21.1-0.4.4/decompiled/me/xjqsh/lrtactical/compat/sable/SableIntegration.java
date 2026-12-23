package me.xjqsh.lrtactical.compat.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public final class SableIntegration {
   private SableIntegration() {
   }

   public static boolean isLoaded() {
      return ModList.get().isLoaded("sable");
   }

   public static Vec3 worldPosition(Level level, Vec3 position) {
      return isLoaded() ? SableIntegration.SubLevels.worldPosition(level, position) : position;
   }

   public static BlockHitResult worldHit(Level level, BlockHitResult hit) {
      return hit.getType() != Type.MISS && isLoaded() ? SableIntegration.SubLevels.projectHit(level, hit, false) : hit;
   }

   public static BlockHitResult plotHit(Level level, BlockHitResult worldHit) {
      return isLoaded() ? SableIntegration.SubLevels.projectHit(level, worldHit, true) : worldHit;
   }

   @Nullable
   public static Vec3 surfaceNormal(Level level, BlockHitResult hit) {
      return isLoaded() ? SableIntegration.SubLevels.surfaceNormal(level, hit) : null;
   }

   @Nullable
   public static UUID subLevelId(Level level, BlockPos blockPos) {
      return isLoaded() ? SableIntegration.SubLevels.subLevelId(level, blockPos) : null;
   }

   @Nullable
   public static SableIntegration.AttachmentPose attachmentPose(
      Level level, UUID id, BlockPos blockPos, Vec3 plotPosition, Direction face, @Nullable Float partialTick
   ) {
      return isLoaded() ? SableIntegration.SubLevels.attachmentPose(level, id, blockPos, plotPosition, face, partialTick) : null;
   }

   public static boolean blocksSight(Level level, Entity caster, Vec3 start, Vec3 end) {
      return isLoaded() && SableIntegration.SubLevels.blocksSight(level, caster, start, end);
   }

   public record AttachmentPose(Vec3 position, Vec3 normal, Quaternionf orientation) {
   }

   private static final class SubLevels {
      private static Vec3 worldPosition(Level level, Vec3 position) {
         return Sable.HELPER.projectOutOfSubLevel(level, position);
      }

      @Nullable
      private static SubLevel subLevel(Level level, BlockPos blockPos) {
         SubLevel subLevel = Sable.HELPER.getContaining(level, blockPos);
         return subLevel != null && !subLevel.isRemoved() ? subLevel : null;
      }

      private static BlockHitResult projectHit(Level level, BlockHitResult hit, boolean toPlot) {
         SubLevel subLevel = subLevel(level, hit.getBlockPos());
         if (subLevel == null) {
            return hit;
         }

         Pose3dc pose = subLevel.logicalPose();
         Vec3 location = toPlot ? pose.transformPositionInverse(hit.getLocation()) : pose.transformPosition(hit.getLocation());
         return new BlockHitResult(location, hit.getDirection(), hit.getBlockPos(), hit.isInside());
      }

      @Nullable
      private static Vec3 surfaceNormal(Level level, BlockHitResult hit) {
         SubLevel subLevel = subLevel(level, hit.getBlockPos());
         return subLevel == null ? null : normal(subLevel.logicalPose(), hit.getDirection());
      }

      @Nullable
      private static UUID subLevelId(Level level, BlockPos blockPos) {
         SubLevel subLevel = subLevel(level, blockPos);
         return subLevel == null ? null : subLevel.getUniqueId();
      }

      @Nullable
      private static SableIntegration.AttachmentPose attachmentPose(
         Level level, UUID id, BlockPos blockPos, Vec3 plotPosition, Direction face, @Nullable Float partialTick
      ) {
         SubLevel subLevel = subLevel(level, blockPos);
         if (subLevel != null && id.equals(subLevel.getUniqueId())) {
            Pose3dc pose = (Pose3dc)(partialTick != null && subLevel instanceof ClientSubLevel client ? client.renderPose(partialTick) : subLevel.logicalPose());
            return new SableIntegration.AttachmentPose(pose.transformPosition(plotPosition), normal(pose, face), pose.orientation().get(new Quaternionf()));
         } else {
            return null;
         }
      }

      private static Vec3 normal(Pose3dc pose, Direction face) {
         return pose.transformNormal(Vec3.atLowerCornerOf(face.getNormal())).normalize();
      }

      private static boolean blocksSight(Level level, Entity caster, Vec3 start, Vec3 end) {
         BoundingBox3d bounds = new BoundingBox3d(start, end).expand(1.0E-7);
         CollisionContext collision = CollisionContext.of(caster);

         for (SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, bounds)) {
            if (!subLevel.isRemoved()) {
               Pose3dc pose = subLevel.logicalPose();
               Vec3 localStart = pose.transformPositionInverse(start);
               Vec3 localEnd = pose.transformPositionInverse(end);
               boolean blocked = (Boolean)BlockGetter.traverseBlocks(localStart, localEnd, level, (world, pos) -> {
                  if (subLevel(level, pos) != subLevel) {
                     return null;
                  } else {
                     BlockState state = world.getBlockState(pos);
                     if (state.getLightBlock(world, pos) == 0) {
                        return null;
                     } else {
                        return state.getCollisionShape(world, pos, collision).clip(localStart, localEnd, pos) == null ? null : Boolean.TRUE;
                     }
                  }
               }, world -> Boolean.FALSE);
               if (blocked) {
                  return true;
               }
            }
         }

         return false;
      }
   }
}
