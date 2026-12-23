package com.tacz.guns.compat.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3dc;

final class SableClientCompat {
   private SableClientCompat() {
   }

   @Nullable
   static SableCompat.BlockRenderPose blockRenderPose(BlockEntity blockEntity, float partialTick) {
      ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);
      if (subLevel != null && !subLevel.isRemoved()) {
         Pose3dc pose = subLevel.renderPose(partialTick);
         BlockPos pos = blockEntity.getBlockPos();
         Vector3dc scale = pose.scale();
         return new SableCompat.BlockRenderPose(
            pose.transformPosition(Vec3.atLowerCornerOf(pos)),
            pose.transformPosition(Vec3.atCenterOf(pos)),
            new Matrix4f().rotation(new Quaternionf(pose.orientation())).scale((float)scale.x(), (float)scale.y(), (float)scale.z())
         );
      } else {
         return null;
      }
   }

   @Nullable
   static SableCompat.BulletHoleAttachment attachBulletHole(Level level, BlockPos pos, Vec3 position) {
      ClientSubLevel subLevel = Sable.HELPER.getContainingClient(pos);
      if (subLevel != null && !subLevel.isRemoved()) {
         Vec3 localPosition = SableCompatImpl.toLocalPosition(level, pos, position);
         return new SableClientCompat.Attachment(subLevel, localPosition);
      } else {
         return null;
      }
   }

   private record Attachment(ClientSubLevel subLevel, Vec3 localPosition) implements SableCompat.BulletHoleAttachment {
      @Override
      public Vec3 worldPosition() {
         return this.subLevel.logicalPose().transformPosition(this.localPosition);
      }

      @Override
      public SableCompat.BulletHolePose renderPose(Direction direction, float partialTick) {
         Pose3dc pose = this.subLevel.renderPose(partialTick);
         return new SableCompat.BulletHolePose(
            pose.transformPosition(this.localPosition), pose.orientation().get(new Quaternionf()).mul(direction.getRotation())
         );
      }

      @Override
      public boolean isRemoved() {
         return this.subLevel.isRemoved();
      }
   }
}
