package bincnpc.gun.mixin.compat;

import bincnpc.gun.client.animation.LegacyAnimationBridge;
import bincnpc.gun.client.animation.NpcAnimations;
import net.minecraft.client.model.HumanoidModel;
import net.neoforged.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "top.cnpcseriousanim.anim.AnimationCompat", remap = false)
public abstract class SeriousGunPoseMixin {
   @Inject(method = "applyGunPose(Lnoppes/npcs/entity/EntityNPCInterface;Lnet/minecraft/client/model/HumanoidModel;)V", at = @At("HEAD"), cancellable = true)
   private static void cnpcgun$weaponPose(EntityNPCInterface npc, HumanoidModel<?> model, CallbackInfo ci) {
      if (NpcAnimations.gunPose(npc)) {
         if (ModList.get().isLoaded("playeranimator")) {
            LegacyAnimationBridge.clearBends(model);
         }

         ci.cancel();
      }
   }
}
