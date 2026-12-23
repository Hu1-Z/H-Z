package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.ModelPartWrapperRaw;
import net.minecraft.client.model.geom.ModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.parts.ModelPartWrapper;
import noppes.npcs.shared.client.model.NopModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@OnlyIn(Dist.CLIENT)
@Mixin(value = ModelPartWrapper.class, remap = false)
public abstract class MixinModelPartWrapperRaw implements ModelPartWrapperRaw {
   @Shadow(remap = false)
   protected ModelPart mcPart;
   @Shadow(remap = false)
   protected NopModelPart mpmPart;

   @Unique
   @Override
   public void cnpcplus$setPosRaw(float x, float y, float z) {
      if (this.mcPart != null) {
         this.mcPart.setPos(x, y, z);
      } else if (this.mpmPart != null) {
         this.mpmPart.setPos(x, y, z);
      }
   }

   @Unique
   @Override
   public void cnpcplus$setRotRaw(float x, float y, float z) {
      if (this.mcPart != null) {
         this.mcPart.setRotation(x, y, z);
      } else if (this.mpmPart != null) {
         this.mpmPart.xRot = x;
         this.mpmPart.yRot = y;
         this.mpmPart.zRot = z;
      }
   }
}
