package dev.hz.undead.mixin;

import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.hz.undead.Afflictions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FieldMedicine.class, remap = false)
abstract class AcidLimbMixin {
    @Inject(method="environmentalPart(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/damagesource/DamageSource;)Ldev/fieldmed/BodyPart;",
            at=@At("HEAD"), cancellable=true, remap=false, require=1)
    private static void hzundead$corrosion(ServerPlayer player, DamageSource source, CallbackInfoReturnable<BodyPart> cir) {
        if (source instanceof Afflictions.AcidDamage acid) cir.setReturnValue(acid.limb);
    }
}
