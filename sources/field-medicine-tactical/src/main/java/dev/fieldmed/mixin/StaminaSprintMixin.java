package dev.fieldmed.mixin;

import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Stamina;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=FieldMedicine.class,remap=false)
abstract class StaminaSprintMixin {
    @Inject(method="sprintBlocked",at=@At("HEAD"),cancellable=true)
    private static void hzsurvival$exhausted(Player player,CallbackInfoReturnable<Boolean> ci){
        if(Stamina.blocked(player))ci.setReturnValue(true);
    }
}
