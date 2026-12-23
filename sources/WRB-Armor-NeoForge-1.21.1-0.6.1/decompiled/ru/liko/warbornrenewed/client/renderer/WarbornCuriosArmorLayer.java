package ru.liko.warbornrenewed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.content.item.RebBackpackItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public class WarbornCuriosArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
   public WarbornCuriosArmorLayer(RenderLayerParent<T, M> renderer) {
      super(renderer);
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      for (SlotResult slotResult : CuriosApi.getCuriosHelper().findCurios(entity, stack -> stack.getItem() instanceof WarbornArmorItem)) {
         if (slotResult.slotContext().visible()) {
            ItemStack itemStack = slotResult.stack();
            WarbornArmorItem armorItem = (WarbornArmorItem)itemStack.getItem();

            try {
               WarbornCuriosArmorRenderer armorRenderer = new WarbornCuriosArmorRenderer(armorItem);
               ((HumanoidModel)this.getParentModel()).copyPropertiesTo(armorRenderer);
               EquipmentSlot slot = armorItem.getType().getSlot();
               armorRenderer.prepForRender(entity, itemStack, slot, (HumanoidModel)this.getParentModel());
               armorRenderer.renderToBuffer(
                  poseStack,
                  bufferSource.getBuffer(RenderType.entityTranslucent(armorRenderer.getTextureLocation(armorItem))),
                  packedLight,
                  OverlayTexture.NO_OVERLAY,
                  -1
               );
            } catch (Exception var20) {
            }
         }
      }

      for (SlotResult slotResult : CuriosApi.getCuriosHelper().findCurios(entity, stack -> stack.getItem() instanceof RebBackpackItem)) {
         if (slotResult.slotContext().visible()) {
            ItemStack itemStack = slotResult.stack();
            if (itemStack.getItem() instanceof RebBackpackItem backpackItem) {
               try {
                  RebBackpackArmorRenderer backpackRenderer = new RebBackpackArmorRenderer(backpackItem);
                  ((HumanoidModel)this.getParentModel()).copyPropertiesTo(backpackRenderer);
                  backpackRenderer.crouching = ((HumanoidModel)this.getParentModel()).crouching;
                  backpackRenderer.young = ((HumanoidModel)this.getParentModel()).young;
                  backpackRenderer.riding = ((HumanoidModel)this.getParentModel()).riding;
                  EquipmentSlot slot = EquipmentSlot.CHEST;
                  backpackRenderer.prepForRender(entity, itemStack, slot, (HumanoidModel)this.getParentModel());
                  backpackRenderer.renderToBuffer(
                     poseStack,
                     bufferSource.getBuffer(RenderType.entityTranslucent(backpackRenderer.getTextureLocation(backpackItem))),
                     packedLight,
                     OverlayTexture.NO_OVERLAY,
                     -1
                  );
               } catch (Exception var19) {
               }
            }
         }
      }
   }
}
