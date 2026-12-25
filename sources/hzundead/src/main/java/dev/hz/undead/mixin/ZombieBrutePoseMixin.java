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
@Mixin(targets="net.petemc.mutantszombies.client.model.ZombieBruteModel",remap=false)
abstract class ZombieBrutePoseMixin {
    @Shadow(remap=false) @Final public ModelPart torso;
    @Shadow(remap=false) @Final public ModelPart head;
    @Shadow(remap=false) @Final public ModelPart left_arm;
    @Shadow(remap=false) @Final public ModelPart right_arm;

    @Inject(method="setupAnim(Lnet/petemc/mutantszombies/entity/ZombieBruteEntity;FFFFF)V",at=@At("TAIL"),remap=false,require=1)
    private void hzundead$attack(@Coerce Entity mob,float limb,float amount,float age,float yaw,float pitch,CallbackInfo ci) {
        AttackVisual.bruteLook(head,yaw,pitch);
        AttackVisual.pose(mob,age,torso,head,left_arm,right_arm);
    }
}
