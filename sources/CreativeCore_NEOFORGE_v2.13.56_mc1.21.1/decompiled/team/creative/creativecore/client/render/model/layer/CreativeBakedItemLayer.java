package team.creative.creativecore.client.render.model.layer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public interface CreativeBakedItemLayer {
   @Nullable
   default CreativeBakedItemLayer resolve(ItemStack stack) {
      return this;
   }

   void render(ItemRenderer var1, ItemStack var2, ItemDisplayContext var3, boolean var4, PoseStack var5, MultiBufferSource var6, int var7, int var8);

   class CreativeBakedItemLayerWrapper implements CreativeBakedItemLayer {
      public final BakedModel model;

      public CreativeBakedItemLayerWrapper(BakedModel model) {
         this.model = model;
      }

      @Override
      public void render(
         ItemRenderer renderer,
         ItemStack stack,
         ItemDisplayContext context,
         boolean left,
         PoseStack pose,
         MultiBufferSource buffer,
         int packedLight,
         int packedOverlay
      ) {
         boolean flat = context == ItemDisplayContext.GUI && !this.model.usesBlockLight();
         if (flat) {
            Lighting.setupForFlatItems();
         }

         renderer.render(stack, context, left, pose, buffer, packedLight, packedOverlay, this.model);
         if (buffer instanceof BufferSource s) {
            s.endBatch();
         }

         if (flat) {
            Lighting.setupFor3DItems();
         }
      }
   }
}
