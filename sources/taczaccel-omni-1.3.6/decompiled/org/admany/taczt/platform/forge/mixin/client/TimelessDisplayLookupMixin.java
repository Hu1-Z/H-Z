package org.admany.taczt.platform.forge.mixin.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import org.admany.taczt.platform.forge.client.BulletRenderLookupCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TimelessAPI.class, remap = false)
public abstract class TimelessDisplayLookupMixin {
   @Redirect(
      method = "getGunDisplay(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tacz/guns/api/TimelessAPI;getGunDisplay(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;"
      )
   )
   private static Optional<GunDisplayInstance> taczt$cacheResolvedDisplay(ResourceLocation displayId, ResourceLocation gunId) {
      return BulletRenderLookupCache.getGunDisplay(displayId, gunId);
   }
}
