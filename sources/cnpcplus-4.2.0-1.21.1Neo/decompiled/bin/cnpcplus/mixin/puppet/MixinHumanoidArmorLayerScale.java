package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.accessor.EquipmentModelDataAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.ModelPartConfig;
import noppes.npcs.entity.EntityCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HumanoidArmorLayer.class, remap = false)
public class MixinHumanoidArmorLayerScale {
   @Unique
   private final ThreadLocal<Boolean> cnpcplus$didPush = ThreadLocal.withInitial(() -> false);

   @Inject(
      method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
      at = @At("HEAD")
   )
   private void cnpcplus$pushScale(
      PoseStack poseStack,
      MultiBufferSource buffer,
      LivingEntity entity,
      EquipmentSlot slot,
      int packedLight,
      HumanoidModel<?> model,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch,
      CallbackInfo ci
   ) {
      if (entity instanceof EntityCustomNpc npc && npc.modelData != null) {
         ModelPartConfig config = this.cnpcplus$getConfigForSlot(slot, (EquipmentModelDataAccessor)npc.modelData);
         if (config != null && (config.scaleX != 1.0F || config.scaleY != 1.0F || config.scaleZ != 1.0F)) {
            poseStack.pushPose();
            poseStack.scale(config.scaleX, config.scaleY, config.scaleZ);
            this.cnpcplus$didPush.set(true);
         } else {
            this.cnpcplus$didPush.set(false);
         }
      } else {
         this.cnpcplus$didPush.set(false);
      }
   }

   @Inject(
      method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
      at = @At("RETURN")
   )
   private void cnpcplus$popScale(
      PoseStack poseStack,
      MultiBufferSource buffer,
      LivingEntity entity,
      EquipmentSlot slot,
      int packedLight,
      HumanoidModel<?> model,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch,
      CallbackInfo ci
   ) {
      if (this.cnpcplus$didPush.get()) {
         poseStack.popPose();
         this.cnpcplus$didPush.set(false);
      }
   }

   @Unique
   private ModelPartConfig cnpcplus$getConfigForSlot(EquipmentSlot slot, EquipmentModelDataAccessor acc) {
      return switch (slot) {
         case HEAD -> acc.getHelmet();
         case CHEST -> acc.getChestplate();
         case LEGS -> acc.getLeggings();
         case FEET -> acc.getBoots();
         default -> null;
      };
   }
}
