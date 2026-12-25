package dev.fieldmed.mixin;
import dev.fieldmed.Kit;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Leave vanilla and other mods' drops intact; old remains remain readable. */
@Mixin(value=Kit.class,remap=false)
abstract class NoNewRemainsMixin {
    @Inject(method="drops",at=@At("HEAD"),cancellable=true)
    private static void fieldmed$noNewRemains(LivingDropsEvent event,CallbackInfo ci){ci.cancel();}
}
