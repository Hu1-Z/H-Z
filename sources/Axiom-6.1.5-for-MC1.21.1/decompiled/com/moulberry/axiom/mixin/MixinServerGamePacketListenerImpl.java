package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_3222;
import net.minecraft.class_3244;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_3244.class)
public class MixinServerGamePacketListenerImpl {
   @Shadow
   public class_3222 field_14140;

   @WrapOperation(method = "method_12063", at = @At(value = "FIELD", target = "Lnet/minecraft/class_3222;field_5960:Z"))
   public boolean handleMovePlayer_noPhysics(class_3222 instance, Operation<Boolean> original) {
      return AxiomServer.canUseAxiom(this.field_14140, AxiomPermission.PLAYER_BYPASS_MOVEMENT_RESTRICTIONS) && instance.method_31549().field_7479
         ? true
         : (Boolean)original.call(new Object[]{instance});
   }

   @WrapOperation(method = "method_12063", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_3244;method_52402()Z"))
   public boolean handleMovePlayerIsSingleplayerOwner(class_3244 instance, Operation<Boolean> original) {
      return AxiomServer.canUseAxiom(this.field_14140, AxiomPermission.PLAYER_BYPASS_MOVEMENT_RESTRICTIONS)
         ? true
         : (Boolean)original.call(new Object[]{instance});
   }
}
