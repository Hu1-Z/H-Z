package dev.swingingsigns.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

public final class SignPose {
   private SignPose() {
   }

   public static boolean begin(PoseStack pose, BlockPos pos, BlockState state, float partialTick) {
      return begin(pose, pos, state, partialTick, false);
   }

   public static boolean begin(PoseStack pose, BlockPos pos, BlockState state, float partialTick, boolean always) {
      if (SwingingSignsClient.active() && pos != null && state != null) {
         try {
            float a = Swing.swings(state) ? Swing.angle(pos, state, partialTick) : 0.0F;
            if (a == 0.0F && !always) {
               return false;
            }

            double yaw = Math.toRadians(Swing.yawDegrees(state));
            Quaternionf rotation = a == 0.0F ? null : new Quaternionf().rotationAxis(-a, (float)Math.cos(yaw), 0.0F, (float)Math.sin(yaw));
            pose.pushPose();
            if (rotation != null) {
               pose.rotateAround(rotation, 0.5F, Swing.pivotY(state), 0.5F);
            }

            return true;
         } catch (RuntimeException e) {
            SwingingSignsClient.fail(e);
            return false;
         }
      } else {
         return false;
      }
   }
}
