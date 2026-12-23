package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.models.SecurityCameraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SecurityCameraItemRenderer extends BlockEntityWithoutLevelRenderer {
   private static final int LENS_COLOR = ARGB32.color(255, 7405567);
   private SecurityCameraModel model;

   public SecurityCameraItemRenderer() {
      super(null, null);
   }

   public void onResourceManagerReload(ResourceManager resourceManager) {
      this.model = null;
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay) {
      if (this.model == null) {
         Minecraft mc = Minecraft.getInstance();
         Context renderingContext = new Context(
            mc.getBlockEntityRenderDispatcher(), mc.getBlockRenderer(), mc.getItemRenderer(), mc.getEntityRenderDispatcher(), mc.getEntityModels(), mc.font
         );
         this.model = new SecurityCameraModel(renderingContext.bakeLayer(ClientHandler.SECURITY_CAMERA_LOCATION));
         this.model.cameraRotationPoint2.visible = false;
         this.model.rotateCameraY(0.0F);
      }

      this.model.renderToBuffer(pose, buffer.getBuffer(RenderType.entitySolid(SecurityCameraRenderer.TEXTURE)), packedLight, packedOverlay, LENS_COLOR);
   }
}
