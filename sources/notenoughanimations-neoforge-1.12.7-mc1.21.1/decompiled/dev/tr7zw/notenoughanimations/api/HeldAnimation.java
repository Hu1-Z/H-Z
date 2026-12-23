package dev.tr7zw.notenoughanimations.api;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Generated;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface HeldAnimation {
   void onLoad();

   boolean applyAnimation(HeldAnimation.HeldAnimationData var1);

   class HeldAnimationData {
      LivingEntity entity;
      EntityModel<?> model;
      ItemStack itemStack;
      HumanoidArm arm;
      PoseStack matrices;
      MultiBufferSource vertexConsumers;
      int light;

      @Generated
      public LivingEntity getEntity() {
         return this.entity;
      }

      @Generated
      public EntityModel<?> getModel() {
         return this.model;
      }

      @Generated
      public ItemStack getItemStack() {
         return this.itemStack;
      }

      @Generated
      public HumanoidArm getArm() {
         return this.arm;
      }

      @Generated
      public PoseStack getMatrices() {
         return this.matrices;
      }

      @Generated
      public MultiBufferSource getVertexConsumers() {
         return this.vertexConsumers;
      }

      @Generated
      public int getLight() {
         return this.light;
      }

      @Generated
      public void setEntity(LivingEntity entity) {
         this.entity = entity;
      }

      @Generated
      public void setModel(EntityModel<?> model) {
         this.model = model;
      }

      @Generated
      public void setItemStack(ItemStack itemStack) {
         this.itemStack = itemStack;
      }

      @Generated
      public void setArm(HumanoidArm arm) {
         this.arm = arm;
      }

      @Generated
      public void setMatrices(PoseStack matrices) {
         this.matrices = matrices;
      }

      @Generated
      public void setVertexConsumers(MultiBufferSource vertexConsumers) {
         this.vertexConsumers = vertexConsumers;
      }

      @Generated
      public void setLight(int light) {
         this.light = light;
      }
   }
}
