package org.admany.taczt.platform.forge.mixin.client;

import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BedrockModel.class, remap = false)
public abstract class BedrockModelDelegateListModernMixin {
   private static final String TACZT$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V";
   @Shadow
   protected List<IFunctionalRenderer> delegateRenderers;

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(value = "NEW", target = "Ljava/util/ArrayList;"),
      require = 1
   )
   private ArrayList<IFunctionalRenderer> taczt$reuseDelegateList() {
      if (this.delegateRenderers instanceof ArrayList<?> list) {
         ArrayList<IFunctionalRenderer> reusable = (ArrayList<IFunctionalRenderer>)list;
         reusable.clear();
         return reusable;
      } else {
         return new ArrayList<>();
      }
   }
}
