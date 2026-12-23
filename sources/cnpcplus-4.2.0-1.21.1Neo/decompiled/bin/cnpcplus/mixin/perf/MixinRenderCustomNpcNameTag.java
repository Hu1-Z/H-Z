package bin.cnpcplus.mixin.perf;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.renderer.RenderCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@OnlyIn(Dist.CLIENT)
@Mixin(value = RenderCustomNpc.class, remap = false)
public abstract class MixinRenderCustomNpcNameTag {
   @Unique
   private static final Component CNPCPLUS_EMPTY = CommonComponents.EMPTY;

   @Redirect(
      method = "render(Lnoppes/npcs/entity/EntityCustomNpc;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;empty()Lnet/minecraft/network/chat/MutableComponent;"),
      require = 0,
      remap = false
   )
   private MutableComponent cnpcplus$reuseEmpty() {
      return CNPCPLUS_EMPTY instanceof MutableComponent mutable ? mutable : Component.empty();
   }
}
