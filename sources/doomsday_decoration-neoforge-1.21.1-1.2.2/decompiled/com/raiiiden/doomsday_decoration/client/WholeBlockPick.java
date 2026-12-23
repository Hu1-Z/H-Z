package com.raiiiden.doomsday_decoration.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WholeBlockPick {
   private static final int SPILL = 2;

   private WholeBlockPick() {
   }

   public static void pick(float partial) {
      Minecraft mc = Minecraft.getInstance();
      Entity camera = mc.getCameraEntity();
      if (camera != null && mc.level != null && mc.player != null && mc.gameMode != null) {
         double reach = mc.player.blockInteractionRange();
         Vec3 eye = camera.getEyePosition(partial);
         Vec3 end = eye.add(camera.getViewVector(partial).scale(reach));
         HitResult current = mc.hitResult;
         double best = current != null && current.getType() != Type.MISS ? eye.distanceToSqr(current.getLocation()) : Double.MAX_VALUE;
         BlockHitResult found = null;
         CollisionContext context = CollisionContext.of(camera);
         BlockPos from = BlockPos.containing(Math.min(eye.x, end.x) - 2.0, Math.min(eye.y, end.y) - 2.0, Math.min(eye.z, end.z) - 2.0);
         BlockPos to = BlockPos.containing(Math.max(eye.x, end.x) + 2.0, Math.max(eye.y, end.y) + 2.0, Math.max(eye.z, end.z) + 2.0);

         for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            BlockState state = mc.level.getBlockState(pos);
            if (!state.isAir()) {
               VoxelShape shape = state.getShape(mc.level, pos, context);
               if (!shape.isEmpty() && !inCell(shape.bounds())) {
                  BlockHitResult hit = shape.clip(eye, end, pos);
                  if (hit != null) {
                     double distance = eye.distanceToSqr(hit.getLocation());
                     if (distance <= best + 1.0E-7) {
                        best = distance;
                        found = new BlockHitResult(inside(hit.getLocation(), pos), hit.getDirection(), pos.immutable(), false);
                     }
                  }
               }
            }
         }

         if (found != null) {
            mc.hitResult = found;
            mc.crosshairPickEntity = null;
         }
      }
   }

   private static boolean inCell(AABB box) {
      return box.minX >= -1.0E-7 && box.minY >= -1.0E-7 && box.minZ >= -1.0E-7 && box.maxX <= 1.0000001 && box.maxY <= 1.0000001 && box.maxZ <= 1.0000001;
   }

   private static Vec3 inside(Vec3 at, BlockPos pos) {
      return new Vec3(
         Mth.clamp(at.x, pos.getX(), pos.getX() + 1.0), Mth.clamp(at.y, pos.getY(), pos.getY() + 1.0), Mth.clamp(at.z, pos.getZ(), pos.getZ() + 1.0)
      );
   }
}
