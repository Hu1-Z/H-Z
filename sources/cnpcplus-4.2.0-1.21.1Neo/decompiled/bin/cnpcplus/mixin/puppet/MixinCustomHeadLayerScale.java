package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.accessor.EquipmentModelDataAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.ModelPartConfig;
import noppes.npcs.entity.EntityCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CustomHeadLayer.class, remap = false)
public class MixinCustomHeadLayerScale {
   @Unique
   private static final ThreadLocal<Boolean> cnpcplus$didPush = ThreadLocal.withInitial(() -> false);

   @Inject(method = "render", at = @At("HEAD"))
   private void cnpcplus$scaleHeadItem(
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      LivingEntity entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch,
      CallbackInfo ci
   ) {
      if (entity instanceof EntityCustomNpc npc && npc.modelData != null) {
         ModelPartConfig config = ((EquipmentModelDataAccessor)npc.modelData).getHelmet();
         if (config != null && (config.scaleX != 1.0F || config.scaleY != 1.0F || config.scaleZ != 1.0F)) {
            poseStack.pushPose();
            poseStack.scale(config.scaleX, config.scaleY, config.scaleZ);
            cnpcplus$didPush.set(true);
         } else {
            cnpcplus$didPush.set(false);
         }
      } else {
         cnpcplus$didPush.set(false);
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void cnpcplus$popHeadItemScale(
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      LivingEntity entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch,
      CallbackInfo ci
   ) {
      if (cnpcplus$didPush.get()) {
         poseStack.popPose();
         cnpcplus$didPush.set(false);
      }
   }
}
