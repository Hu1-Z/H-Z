package top.cnpcplus.mixin;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcplus.stats.HideDelayStore;

@OnlyIn(Dist.CLIENT)
@Mixin(value = RenderNPCInterface.class, remap = false)
public class MixinRenderNPCInterfaceHideDelay {
   @Redirect(
      method = "render(Lnoppes/npcs/entity/EntityNPCInterface;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "FIELD", target = "Lnoppes/npcs/entity/EntityNPCInterface;deathTime:I", ordinal = 0),
      require = 1,
      remap = false
   )
   private int cnpcplus$hideDelayDeathTime(EntityNPCInterface npc) {
      return npc.deathTime < HideDelayStore.get(npc.stats) ? 0 : 21;
   }
}
