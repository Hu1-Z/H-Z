package ru.liko.warbornrenewed.content.armorset;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class WarbornArmorRenderer extends GeoArmorRenderer<WarbornArmorItem> {
   private final ArmorVisualSpec visuals;

   public WarbornArmorRenderer(ArmorVisualSpec visuals, ArmorBonesSpec bones) {
      super(new WarbornArmorModel(visuals));
      this.visuals = visuals;
      bones.apply(this);
   }

   public ResourceLocation getTextureLocation(WarbornArmorItem animatable) {
      ItemStack stack = this.currentStack;
      if (stack != null) {
         String variant = "";
         if (!variant.isEmpty() && this.visuals.variants().containsKey(variant)) {
            return this.visuals.variants().get(variant);
         }
      }

      return super.getTextureLocation(animatable);
   }

   public RenderType getRenderType(WarbornArmorItem animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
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
