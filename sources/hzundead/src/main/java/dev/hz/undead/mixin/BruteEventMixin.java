package dev.hz.undead.mixin;

import dev.hz.undead.GripVisual;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="net.petemc.mutantszombies.entity.ZombieBruteEntity", remap=false)
abstract class BruteEventMixin {
    @Inject(method="handleEntityEvent(B)V", at=@At("HEAD"), cancellable=true, require=0, remap=false)
    private void hzundead$grip(byte code, CallbackInfo ci) {
        if (GripVisual.event((Entity)(Object)this, code)) ci.cancel();
    }
}
