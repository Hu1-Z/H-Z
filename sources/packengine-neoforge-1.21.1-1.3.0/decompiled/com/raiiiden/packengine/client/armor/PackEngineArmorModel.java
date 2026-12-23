package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class PackEngineArmorModel extends HumanoidModel<LivingEntity> {
   private final PackEngineArmorItem item;
   private ItemStack stack = ItemStack.EMPTY;
   @Nullable
   private LivingEntity entity;

   public PackEngineArmorModel(PackEngineArmorItem item) {
      super(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
      this.item = item;
   }

   public PackEngineArmorModel prepare(LivingEntity entity, ItemStack stack) {
      this.entity = entity;
      this.stack = stack;
      return this;
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
      if (this.entity != null && !this.stack.isEmpty() && this.stack.getItem() == this.item) {
         PackEngineArmorRenderer.renderWorn(this.stack, this.entity, this.item.definition().renderAs(), this, poseStack, light);
         resetScale(this.head);
         resetScale(this.hat);
         resetScale(this.body);
         resetScale(this.rightArm);
         resetScale(this.leftArm);
         resetScale(this.rightLeg);
         resetScale(this.leftLeg);
      }
   }

   private static void resetScale(ModelPart part) {
      part.xScale = 1.0F;
      part.yScale = 1.0F;
      part.zScale = 1.0F;
   }
}
