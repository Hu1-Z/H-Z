package dev.hz.undead.mixin;

import dev.hz.undead.CrawlerFence;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="net.petemc.mutantszombies.entity.CrawlerEntity",remap=false)
abstract class CrawlerClimbMixin {
    @Inject(method="onClimbable()Z",at=@At("RETURN"),cancellable=true,remap=false)
    private void hzundead$limit(CallbackInfoReturnable<Boolean> cir) {
        // An uncapped native wall climb could otherwise bypass the validated 3-block route.
        if(!CrawlerFence.nativeClimbAllowed((Mob)(Object)this))cir.setReturnValue(false);
    }
}
