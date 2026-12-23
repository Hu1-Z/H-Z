package com.tacz.guns.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.resource.InternalAssetLoader;
import com.tacz.guns.entity.TargetMinecart;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TargetMinecartRenderer extends MinecartRenderer<TargetMinecart> {
   private static final String HEAD_NAME = "head";
   private static final String HEAD_2_NAME = "head2";

   public TargetMinecartRenderer(Context ctx) {
      super(ctx, ModelLayers.TNT_MINECART);
      this.shadowRadius = 0.25F;
   }

   public static Optional<BedrockModel> getModel() {
      return InternalAssetLoader.getBedrockModel(InternalAssetLoader.TARGET_MINECART_MODEL_LOCATION);
   }

   public ResourceLocation getTextureLocation(TargetMinecart minecart) {
      return InternalAssetLoader.ENTITY_EMPTY_TEXTURE;
   }

   protected void renderMinecartContents(
      TargetMinecart targetMinecart, float pPartialTicks, BlockState pState, PoseStack stack, MultiBufferSource buffer, int pPackedLight
   ) {
      getModel().ifPresent(model -> {
         BedrockPart headModel = model.getNode("head");
         BedrockPart head2Model = model.getNode("head2");
         headModel.visible = false;
         head2Model.visible = false;
         stack.pushPose();
         stack.translate(0.5, 1.875, 0.5);
         stack.scale(1.5F, 1.5F, 1.5F);
         stack.mulPose(Axis.ZN.rotationDegrees(180.0F));
         stack.mulPose(Axis.YN.rotationDegrees(90.0F));
         RenderType renderType = RenderType.entityTranslucent(InternalAssetLoader.TARGET_MINECART_TEXTURE_LOCATION);
         model.render(stack, ItemDisplayContext.NONE, renderType, pPackedLight, OverlayTexture.NO_OVERLAY);
         if (targetMinecart.getGameProfile() instanceof ResolvableProfile gameProfile) {
            stack.translate(0.0, 1.0, -0.28125);
            Minecraft minecraft = Minecraft.getInstance();
            ResourceLocation skin = minecraft.getSkinManager().getInsecureSkin(gameProfile.gameProfile()).texture();
            headModel.visible = true;
            RenderType skullRenderType = RenderType.entityTranslucentCull(skin);
            headModel.render(stack, ItemDisplayContext.NONE, buffer.getBuffer(skullRenderType), pPackedLight, OverlayTexture.NO_OVERLAY);
            head2Model.visible = true;
            stack.translate(0.0, 0.0, 0.01);
            head2Model.render(stack, ItemDisplayContext.NONE, buffer.getBuffer(skullRenderType), pPackedLight, OverlayTexture.NO_OVERLAY);
         }

         stack.popPose();
      });
   }
}
