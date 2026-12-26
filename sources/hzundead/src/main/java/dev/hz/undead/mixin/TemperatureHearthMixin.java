package dev.hz.undead.mixin;

import dev.fieldmed.Climate;
import dev.hz.undead.HearthMath;
import dev.hz.undead.Hearths;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Exact FieldMedicine 1.9.0-alpha.12 integration. Skip the ordinary exposure scan only inside a burning hearth zone. */
@Mixin(targets="dev.fieldmed.Temperature",remap=false)
abstract class TemperatureHearthMixin {
    @Shadow int units;
    @Shadow private int netRate;
    @Shadow private Climate climate;
    @Inject(method="tick(Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;)V",
        at=@At(value="INVOKE",target="Ldev/fieldmed/ThermalRules;get(Lnet/minecraft/server/level/ServerPlayer;)Ldev/fieldmed/ThermalRules;",remap=false),
        cancellable=true,remap=false,require=1)
    private void hzundead$hearthComfort(ServerPlayer player,@Coerce Object state,CallbackInfo ci){
        if(!Hearths.activeAt(player.serverLevel(),player.blockPosition()))return;
        int next=HearthMath.normalize(units);
        netRate=next-units;units=next;climate=Climate.MILD;
        ci.cancel();
    }
}
