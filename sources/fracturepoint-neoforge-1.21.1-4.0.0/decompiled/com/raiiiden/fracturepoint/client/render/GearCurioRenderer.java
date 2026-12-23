package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.client.armor.PackEngineArmorRenderer;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class GearCurioRenderer implements ICurioRenderer {
   private final PackEngineArmorItem item;

   public GearCurioRenderer(PackEngineArmorItem item) {
      this.item = item;
   }

   public <T extends LivingEntity, M extends EntityModel<T>> void render(
      ItemStack stack,
      SlotContext slotContext,
      PoseStack poseStack,
      RenderLayerParent<T, M> parent,
      MultiBufferSource buffers,
      int light,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (parent.getModel() instanceof HumanoidModel<?> humanoid) {
         PackEngineArmorRenderer.renderWorn(stack, slotContext.entity(), this.item.definition().renderAs(), humanoid, poseStack, buffers, light);
      }
   }
}
