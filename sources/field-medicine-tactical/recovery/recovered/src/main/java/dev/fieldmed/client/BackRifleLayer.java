package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.fieldmed.BackRifleSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class BackRifleLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   public BackRifleLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> var1) {
      super(var1);
   }

   public void render(
      PoseStack var1, MultiBufferSource var2, int var3, AbstractClientPlayer var4, float var5, float var6, float var7, float var8, float var9, float var10
   ) {
      if (!var4.isSpectator() && var4.isAlive() && !var4.isInvisible()) {
         BackRifleSync.State var11 = BackRifleClient.state(var4);
         if (var11 != null && var11.managed() && (!var11.first().isEmpty() || !var11.second().isEmpty())) {
            var1.pushPose();

            try {
               ((PlayerModel)this.getParentModel()).body.translateAndRotate(var1);
               draw(var1, var2, var3, var4, var11.first(), 0);
               draw(var1, var2, var3, var4, var11.second(), 1);
            } finally {
               var1.popPose();
            }
         }
      }
   }

   private static void draw(PoseStack var0, MultiBufferSource var1, int var2, AbstractClientPlayer var3, ItemStack var4, int var5) {
      if (!var4.isEmpty()) {
         var0.pushPose();

         try {
            var0.translate(var5 == 0 ? -0.19F : 0.19F, 0.36F, 0.30F);
            var0.scale(-0.5F, -0.5F, 0.5F);
            var0.mulPose(Axis.YP.rotationDegrees(90.0F));
            var0.mulPose(Axis.ZP.rotationDegrees(90.0F));
            Minecraft.getInstance()
               .getItemRenderer()
               .renderStatic(var4, ItemDisplayContext.FIXED, var2, OverlayTexture.NO_OVERLAY, var0, var1, var3.level(), var3.getId());
         } finally {
            var0.popPose();
         }
      }
   }
}
