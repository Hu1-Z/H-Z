package com.concorddeco.client.handheld;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

public class HandheldModel extends BakedModelWrapper<BakedModel> {
   private final BakedModel inHand;

   public HandheldModel(BakedModel original) {
      super(original);
      this.inHand = new BakedModelWrapper<BakedModel>(original) {
         public boolean isCustomRenderer() {
            return true;
         }

         public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            return this;
         }
      };
   }

   public BakedModel original() {
      return this.originalModel;
   }

   public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
      return !context.firstPerson() && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND && context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
         ? this.originalModel.applyTransform(context, pose, leftHand)
         : this.inHand;
   }
}
