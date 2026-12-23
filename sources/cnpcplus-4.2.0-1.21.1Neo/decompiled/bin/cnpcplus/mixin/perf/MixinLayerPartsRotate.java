package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.ModelPartWrapperRaw;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.layer.LayerParts;
import noppes.npcs.client.parts.ModelPartWrapper;
import noppes.npcs.shared.common.util.NopVector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@OnlyIn(Dist.CLIENT)
@Mixin(value = LayerParts.class, remap = false)
public abstract class MixinLayerPartsRotate {
   @Redirect(
      method = "rotate",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/client/parts/ModelPartWrapper;setRot(Lnoppes/npcs/shared/common/util/NopVector3f;)V"),
      require = 0,
      remap = false
   )
   private void cnpcplus$setRotNoAlloc(ModelPartWrapper wrapper, NopVector3f rot) {
      if (wrapper instanceof ModelPartWrapperRaw raw) {
         raw.cnpcplus$setRotRaw(rot.x, rot.y, rot.z);
      } else {
         wrapper.setRot(rot);
      }
   }

   @Redirect(
      method = "rotate",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/client/parts/ModelPartWrapper;setPos(Lnoppes/npcs/shared/common/util/NopVector3f;)V"),
      require = 0,
      remap = false
   )
   private void cnpcplus$setPosNoAlloc(ModelPartWrapper wrapper, NopVector3f pos) {
      if (wrapper instanceof ModelPartWrapperRaw raw) {
         raw.cnpcplus$setPosRaw(pos.x, pos.y, pos.z);
      } else {
         wrapper.setPos(pos);
      }
   }
}
