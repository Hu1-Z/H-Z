package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import java.util.Optional;
import net.minecraft.class_2960;
import org.admany.taczt.platform.fabric.v21.client.BulletRenderLookupCache;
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
   private static Optional<GunDisplayInstance> taczt$cacheResolvedDisplay(class_2960 displayId, class_2960 gunId) {
      return BulletRenderLookupCache.getGunDisplay(displayId, gunId);
   }
}
