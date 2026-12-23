package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.compat.tacz.TaczAmmo;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractGunItem.class)
public class TaczGunItemMixin {
   @Inject(method = "canReload", at = @At("RETURN"), cancellable = true, remap = false)
   private void fracturepoint$reloadFromPouches(LivingEntity shooter, ItemStack gun, CallbackInfoReturnable<Boolean> cir) {
      if (!(Boolean)cir.getReturnValue() && shooter instanceof Player player) {
         AbstractGunItem self = (AbstractGunItem)this;
         CommonGunIndex index = (CommonGunIndex)TimelessAPI.getCommonGunIndex(self.getGunId(gun)).orElse(null);
         if (index != null) {
            if (self.getCurrentAmmoCount(gun) < AttachmentDataUtils.getAmmoCountWithAttachment(gun, index.getGunData())) {
               if (TaczAmmo.has(player, gun)) {
                  cir.setReturnValue(true);
               }
            }
         }
      }
   }
}
