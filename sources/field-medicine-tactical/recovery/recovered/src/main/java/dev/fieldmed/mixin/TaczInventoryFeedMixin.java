package dev.fieldmed.mixin;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import dev.fieldmed.PocketAmmo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Inventory-fed guns use a separate availability check before shooting. */
@Mixin(value=AbstractGunItem.class,remap=false)
abstract class TaczInventoryFeedMixin {
    @Inject(method="hasInventoryAmmo",at=@At("RETURN"),cancellable=true,require=1)
    private void hzsurvival$feed(LivingEntity shooter,ItemStack gun,boolean needCheck,CallbackInfoReturnable<Boolean> cir){
        if(!cir.getReturnValue()&&shooter instanceof Player p&&needCheck
            &&((AbstractGunItem)(Object)this).useInventoryAmmo(gun)&&PocketAmmo.count(p,gun)>0)cir.setReturnValue(true);
    }
}
