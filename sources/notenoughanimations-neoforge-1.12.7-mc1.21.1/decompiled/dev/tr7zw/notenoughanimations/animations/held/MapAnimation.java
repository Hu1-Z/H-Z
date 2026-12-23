package dev.tr7zw.notenoughanimations.animations.held;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tr7zw.notenoughanimations.api.HeldAnimation;
import dev.tr7zw.notenoughanimations.util.MapRenderer;
import dev.tr7zw.notenoughanimations.versionless.NEABaseMod;
import dev.tr7zw.transition.mc.MathUtil;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.MapItem;

public class MapAnimation implements HeldAnimation {
   @Override
   public void onLoad() {
   }

   @Override
   public boolean applyAnimation(HeldAnimation.HeldAnimationData data) {
      if (NEABaseMod.config.enableInWorldMapRendering
         && data.getModel() instanceof ArmedModel armedModel
         && data.getModel() instanceof HumanoidModel<?> humanoid
         && (data.getArm() == HumanoidArm.RIGHT && humanoid.rightArm.visible || data.getArm() == HumanoidArm.LEFT && humanoid.leftArm.visible)) {
         PoseStack matrices = data.getMatrices();
         if (data.getArm() == data.getEntity().getMainArm() && data.getEntity().getMainHandItem().getItem() instanceof MapItem) {
            matrices.pushPose();
            armedModel.translateToHand(data.getArm(), matrices);
            matrices.mulPose(MathUtil.XP.rotationDegrees(-90.0F));
            matrices.mulPose(MathUtil.YP.rotationDegrees(205.0F));
            matrices.mulPose(MathUtil.ZP.rotationDegrees(10.0F));
            boolean bl = data.getArm() == HumanoidArm.LEFT;
            matrices.translate((bl ? -1 : 1) / 16.0F, 0.09 + (data.getEntity().getOffhandItem().isEmpty() ? 0.15 : 0.0), -0.625);
            MapRenderer.renderFirstPersonMap(
               matrices,
               data.getVertexConsumers(),
               data.getLight(),
               data.getItemStack(),
               !data.getEntity().getOffhandItem().isEmpty(),
               data.getEntity().getMainArm() == HumanoidArm.LEFT
            );
            matrices.popPose();
            return true;
         }

         if (data.getArm() != data.getEntity().getMainArm() && data.getEntity().getOffhandItem().getItem() instanceof MapItem) {
            matrices.pushPose();
            armedModel.translateToHand(data.getArm(), matrices);
            matrices.mulPose(MathUtil.XP.rotationDegrees(-90.0F));
            matrices.mulPose(MathUtil.YP.rotationDegrees(200.0F));
            boolean bl = data.getArm() == HumanoidArm.LEFT;
            matrices.translate((bl ? -1 : 1) / 16.0F, 0.125, -0.625);
            MapRenderer.renderFirstPersonMap(matrices, data.getVertexConsumers(), data.getLight(), data.getItemStack(), true, false);
            matrices.popPose();
            return true;
         }
      }

      return false;
   }
}
