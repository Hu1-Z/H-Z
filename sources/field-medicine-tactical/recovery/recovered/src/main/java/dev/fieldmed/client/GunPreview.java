package dev.fieldmed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

final class GunPreview {
   private ItemStack previous = ItemStack.EMPTY;
   private GunDisplayInstance display;
   private GunPreview.Bounds bounds;

   boolean draw(GuiGraphics var1, ItemStack var2, int var3, int var4, int var5, int var6) {
      GunDisplayInstance var7 = (GunDisplayInstance)TimelessAPI.getGunDisplay(var2).orElse(null);
      if (var7 != null && var7.getGunModel() != null && var7.getModelTexture() != null) {
         if (this.display != var7 || !ItemStack.isSameItemSameComponents(this.previous, var2)) {
            this.previous = var2.copy();
            this.display = var7;
            this.bounds = new GunPreview.Bounds();
            this.render(new PoseStack(), var2, var1x -> this.bounds);
            this.bounds.finish();
         }

         float var8 = this.bounds.right - this.bounds.left;
         float var9 = this.bounds.bottom - this.bounds.top;
         if (var8 > 0.0F && var9 > 0.0F) {
            float var10 = Math.min(var5 / var8, var6 / var9);
            PoseStack var11 = var1.pose();
            var1.flush();
            var11.pushPose();

            try {
               var11.translate(var3 + var5 * 0.5F, var4 + var6 * 0.5F, 110.0F);
               var11.scale(var10, var10, var10);
               var11.translate(-(this.bounds.left + this.bounds.right) * 0.5F, -(this.bounds.top + this.bounds.bottom) * 0.5F, 0.0F);
               this.render(var11, var2, var1.bufferSource());
               var1.flush();
            } finally {
               var11.popPose();
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void render(PoseStack var1, ItemStack var2, MultiBufferSource var3) {
      var1.mulPose(Axis.YP.rotationDegrees(-90.0F));
      this.display
         .getGunModel()
         .render(var1, var2, ItemDisplayContext.FIXED, RenderType.entityCutoutNoCull(this.display.getModelTexture()), 15728880, OverlayTexture.NO_OVERLAY, var3);
   }

   private static final class Bounds implements VertexConsumer {
      float left;
      float top;
      float right;
      float bottom;
      private float[] xs = new float[4096];
      private float[] ys = new float[4096];
      private int count;

      private float edge(float[] var1, int var2) {
         int var3 = var2 > 0 ? 0 : this.count - 1;
         int var4 = var3 + var2 * (this.count / 50);

         for (int var5 = var4; var5 != var3; var5 -= var2) {
            if (Math.abs(var1[var5] - var1[var5 - var2]) > 0.25F) {
               return var1[var5];
            }
         }

         return var1[var3];
      }

      void finish() {
         if (this.count > 0) {
            Arrays.sort(this.xs, 0, this.count);
            Arrays.sort(this.ys, 0, this.count);
            this.left = this.edge(this.xs, 1);
            this.right = this.edge(this.xs, -1);
            this.top = this.edge(this.ys, 1);
            this.bottom = this.edge(this.ys, -1);
         }

         this.xs = this.ys = null;
      }

      public VertexConsumer addVertex(float var1, float var2, float var3) {
         if (Float.isFinite(var1) && Float.isFinite(var2)) {
            if (this.count == this.xs.length) {
               this.xs = Arrays.copyOf(this.xs, this.count * 2);
               this.ys = Arrays.copyOf(this.ys, this.count * 2);
            }

            this.xs[this.count] = var1;
            this.ys[this.count++] = var2;
            return this;
         } else {
            return this;
         }
      }

      public VertexConsumer setColor(int var1, int var2, int var3, int var4) {
         return this;
      }

      public VertexConsumer setUv(float var1, float var2) {
         return this;
      }

      public VertexConsumer setUv1(int var1, int var2) {
         return this;
      }

      public VertexConsumer setUv2(int var1, int var2) {
         return this;
      }

      public VertexConsumer setNormal(float var1, float var2, float var3) {
         return this;
      }
   }
}
