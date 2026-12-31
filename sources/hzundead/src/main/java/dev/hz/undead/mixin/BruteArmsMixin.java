package dev.hz.undead.mixin;

import dev.hz.undead.GripVisual;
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
@Mixin(targets="net.petemc.mutantszombies.client.model.ZombieBruteModel", remap=false)
abstract class BruteArmsMixin {
    @Shadow(remap=false) @Final public ModelPart left_arm;
    @Shadow(remap=false) @Final public ModelPart right_arm;

    @Inject(method="prepareMobModel(Lnet/petemc/mutantszombies/entity/ZombieBruteEntity;FFF)V",
            at=@At("TAIL"), require=0, remap=false)
    private void hzundead$lift(@Coerce Entity mob, float limb, float amp, float partial, CallbackInfo ci) {
        float angle = GripVisual.angle(mob, partial);
        if (Float.isFinite(angle)) left_arm.xRot = right_arm.xRot = angle;
    }
}
