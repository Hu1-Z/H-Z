package dev.hz.blood.mixin;
import dev.hz.blood.BleedSync;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tailorworks.betterbloodoverlay_1_20_1.WoundRecord;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.ClientEventHandler",remap=false)
abstract class BloodSpurtMixin {
    @Inject(method="spurt",at=@At("HEAD"),cancellable=true)
    private static void hz$gateSpurt(LivingEntity target,WoundRecord wound,float severity,CallbackInfo ci){
        if(!BleedSync.permitsSpray(target))ci.cancel();
    }
}
