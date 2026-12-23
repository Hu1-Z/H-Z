package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.ResourceLocationCache;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.overlay.OverlayTexturedRectComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@OnlyIn(Dist.CLIENT)
@Mixin(value = OverlayTexturedRectComponent.class, remap = false)
public abstract class MixinOverlayTexturedRect {
   @Redirect(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;tryParse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
      remap = false
   )
   private ResourceLocation cnpcplus$cachedTexture(String raw) {
      return ResourceLocationCache.getOrNull(raw);
   }
}
