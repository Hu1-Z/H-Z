package dev.fieldmed.mixin;

import dev.fieldmed.client.FieldMedicineClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Block future explosion-concussion effects for the synchronized medicine interval. */
@Pseudo
@Mixin(targets="com.vinlanx.explosionoverhaul.client.ConcussionAudioEffect",remap=false)
abstract class ConcussionImmunityMixin {
    @Inject(method="start(FDZZ)V",at=@At("HEAD"),cancellable=true,require=1)
    private static void fieldmed$preventConcussion(float power,double distance,boolean direct,boolean cave,CallbackInfo ci){
        if(FieldMedicineClient.concussionImmune())ci.cancel();
    }
}
