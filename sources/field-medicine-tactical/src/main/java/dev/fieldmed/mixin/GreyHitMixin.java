package dev.fieldmed.mixin;
import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Stamina;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=FieldMedicine.class,remap=false)
abstract class GreyHitMixin {
    @Inject(method="wound",at=@At(value="INVOKE",target="Ldev/fieldmed/FieldMedicine;spreadDamage(Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;F)V"),require=1)
    private static void hzsurvival$greyHit(ServerPlayer p,BodyPart part,float damage,boolean bullet,CallbackInfo ci){
        if(!part.extra())Stamina.greyHit(p);
    }
}
