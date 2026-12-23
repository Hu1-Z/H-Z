package com.raiiiden.fracturepoint.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.fracturepoint.client.vision.ThermalRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
   @Unique
   private static final float LIVING_HEAT_SIGNATURE = 0.85F;
   @Unique
   private static final ResourceLocation CORPSE_TYPE_ID = ResourceLocation.fromNamespaceAndPath("ragdollified", "corpse");
   @Unique
   private static final int CORPSE_COOLING_TICKS = 24000;
   @Unique
   private static EntityType<?> fracturepoint$corpseType;
   @Unique
   private static boolean fracturepoint$corpseTypeResolved;

   @WrapOperation(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
      )
   )
   private void fracturepoint$thermalLivingEntity(
      EntityRenderer<?> renderer,
      Entity entity,
      float rotationYaw,
      float partialTicks,
      PoseStack poseStack,
      MultiBufferSource source,
      int packedLight,
      Operation<Void> original
   ) {
      if (ThermalRender.isRendering()) {
         float signature = fracturepoint$heatSignature(entity);
         if (signature > 0.0F) {
            source = ThermalRender.heatBuffer(source, signature);
            packedLight = 15728880;
         }
      }

      original.call(new Object[]{renderer, entity, rotationYaw, partialTicks, poseStack, source, packedLight});
   }

   @Unique
   private static float fracturepoint$heatSignature(Entity entity) {
      if (entity instanceof LivingEntity) {
         return 0.85F;
      }

      if (entity.getType() != fracturepoint$corpseType()) {
         return 0.0F;
      }

      float cooled = entity.tickCount / 24000.0F;
      return cooled >= 1.0F ? 0.0F : 0.85F * (1.0F - cooled);
   }

   @Unique
   private static EntityType<?> fracturepoint$corpseType() {
      if (!fracturepoint$corpseTypeResolved) {
         fracturepoint$corpseTypeResolved = true;
         fracturepoint$corpseType = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(CORPSE_TYPE_ID);
      }

      return fracturepoint$corpseType;
   }
}
