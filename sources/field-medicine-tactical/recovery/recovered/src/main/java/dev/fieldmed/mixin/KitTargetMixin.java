package dev.fieldmed.mixin;
import dev.fieldmed.Kit;
import dev.fieldmed.PickupTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Kit.class,remap=false)
abstract class KitTargetMixin {
    @Inject(method="target",at=@At("HEAD"),cancellable=true,require=1)
    private static void hzsurvival$pickup(Player player,boolean includeItems,CallbackInfoReturnable<Entity> cir){
        cir.setReturnValue(PickupTarget.find(player,includeItems));
    }
}
