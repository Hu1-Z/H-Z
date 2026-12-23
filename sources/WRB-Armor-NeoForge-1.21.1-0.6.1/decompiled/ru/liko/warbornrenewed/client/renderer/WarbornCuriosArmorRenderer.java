package ru.liko.warbornrenewed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import ru.liko.warbornrenewed.content.armorset.ArmorBonesSpec;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorModel;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class WarbornCuriosArmorRenderer extends GeoArmorRenderer<WarbornArmorItem> {
   public WarbornCuriosArmorRenderer(WarbornArmorItem item) {
      super(new WarbornArmorModel(item.getVisuals()));
      ArmorBonesSpec bones = item.getBones();
      if (bones != null) {
         bones.apply(this);
      } else {
         ArmorBonesSpec.defaults(item.getType()).apply(this);
      }
   }

   public void actuallyRender(
      PoseStack poseStack,
      WarbornArmorItem animatable,
      BakedGeoModel model,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
   }
}
