package dev.fieldmed.mixin;
import dev.fieldmed.PocketAmmo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FP already routes reload, consumption, client animation and HUD via this bridge. */
@Pseudo
@Mixin(targets="com.raiiiden.fracturepoint.compat.tacz.TaczAmmo",remap=false)
abstract class TaczPocketAmmoMixin {
    @Inject(method="count",at=@At("HEAD"),cancellable=true,require=1)
    private static void hzsurvival$count(Player player,ItemStack gun,CallbackInfoReturnable<Integer> cir){
        if(PocketAmmo.active(player))cir.setReturnValue(PocketAmmo.count(player,gun));
    }
    @Inject(method="extract",at=@At("HEAD"),cancellable=true,require=1)
    private static void hzsurvival$extract(Player player,ItemStack gun,int needed,CallbackInfoReturnable<Integer> cir){
        if(PocketAmmo.active(player))cir.setReturnValue(PocketAmmo.extract(player,gun,needed));
    }
}
