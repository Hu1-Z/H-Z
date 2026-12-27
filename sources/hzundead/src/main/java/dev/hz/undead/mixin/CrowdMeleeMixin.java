package dev.hz.undead.mixin;

import dev.hz.undead.CrowdCombat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
abstract class CrowdMeleeMixin {
    @Inject(method="doHurtTarget(Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void hzundead$grapple(Entity target,CallbackInfoReturnable<Boolean> cir){
        if(CrowdCombat.interceptVanilla((Mob)(Object)this,target))cir.setReturnValue(false);
    }
}
