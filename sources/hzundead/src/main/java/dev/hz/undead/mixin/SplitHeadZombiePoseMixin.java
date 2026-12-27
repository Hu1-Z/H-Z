package dev.hz.undead.mixin;

import dev.hz.undead.AttackVisual;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="net.petemc.mutantszombies.client.model.SplitHeadZombieModel",remap=false)
abstract class SplitHeadZombiePoseMixin {
    @Shadow(remap=false) @Final private ModelPart torso;
    @Shadow(remap=false) @Final private ModelPart head1;
    @Shadow(remap=false) @Final private ModelPart head2;

    @Inject(method="setupAnim(Lnet/petemc/mutantszombies/entity/SplitHeadZombieEntity;FFFFF)V",at=@At("TAIL"),remap=false,require=1)
    private void hzundead$attack(@Coerce Entity mob,float limb,float amount,float age,float yaw,float pitch,CallbackInfo ci) {
        AttackVisual.jaws(mob,age,torso,head1,head2);
        AttackVisual.duck(mob,age,torso,head1,head2);
    }
}
