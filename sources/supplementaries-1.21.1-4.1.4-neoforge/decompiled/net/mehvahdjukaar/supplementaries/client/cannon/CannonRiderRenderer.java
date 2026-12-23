package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.player.Player;

public class CannonRiderRenderer {
   private static final float HEAD_PIVOT_HEIGHT = 1.75F;
   private static boolean renderingFromCannon = false;

   public static boolean isRenderingFromInsideCannon() {
      return renderingFromCannon;
   }

   public static void renderRider(CannonBlockTile cannon, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      Player rider = cannon.getRider();
      if (rider != null && !rider.isInvisible()) {
         EntityRenderer<? super Player> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(rider);
         poseStack.pushPose();
         poseStack.translate(0.0F, -0.125F, 0.40625F);
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
         poseStack.translate(0.0F, -1.75F, 0.0F);
         float headYaw = rider.yHeadRot;
         float headYawO = rider.yHeadRotO;
         float pitch = rider.getXRot();
         float pitchO = rider.xRotO;
         rider.yHeadRot = rider.yBodyRot;
         rider.yHeadRotO = rider.yBodyRotO;
         rider.setXRot(0.0F);
         rider.xRotO = 0.0F;
         renderingFromCannon = true;

         try {
            renderer.render(rider, 0.0F, partialTick, poseStack, bufferSource, packedLight);
         } finally {
            renderingFromCannon = false;
            rider.yHeadRot = headYaw;
            rider.yHeadRotO = headYawO;
            rider.setXRot(pitch);
            rider.xRotO = pitchO;
         }

         poseStack.popPose();
      }
   }
}
