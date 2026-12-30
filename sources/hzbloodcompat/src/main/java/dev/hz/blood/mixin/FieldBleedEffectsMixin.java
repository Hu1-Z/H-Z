package dev.hz.blood.mixin;

import dev.hz.blood.BleedPolicy;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="dev.fieldmed.HealthEffects",remap=false)
abstract class FieldBleedEffectsMixin {
    // Only the visual emission repeats. Blood loss, the drip clock and all healing stay untouched.
    @Redirect(method="updateBlood",at=@At(value="INVOKE",target="Ldev/fieldmed/HealthNetwork;drip(Lnet/minecraft/server/level/ServerPlayer;I)V",remap=false))
    private static void hz$scaleDrips(ServerPlayer player,int intensity){
        BleedPolicy.repeatDrip(intensity,level->FieldNetworkInvoker.hz$drip(player,level));
    }
}
