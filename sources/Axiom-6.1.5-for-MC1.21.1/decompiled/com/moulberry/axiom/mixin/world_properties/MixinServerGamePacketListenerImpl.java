package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.hooks.ServerGamePacketListenerImplExt;
import com.moulberry.axiom.packets.AxiomClientboundAckWorldProperties;
import net.minecraft.class_3222;
import net.minecraft.class_3244;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3244.class)
public abstract class MixinServerGamePacketListenerImpl implements ServerGamePacketListenerImplExt {
   @Shadow
   public class_3222 field_14140;
   @Unique
   private int ackWorldPropertiesUpTo = -1;

   @Override
   public void ackWorldPropertiesUpTo(int updateId) {
      this.ackWorldPropertiesUpTo = Math.max(this.ackWorldPropertiesUpTo, updateId);
   }

   @Inject(method = "method_18784", at = @At("HEAD"))
   public void tick(CallbackInfo ci) {
      if (this.ackWorldPropertiesUpTo > -1) {
         new AxiomClientboundAckWorldProperties(this.ackWorldPropertiesUpTo).send(this.field_14140);
         this.ackWorldPropertiesUpTo = -1;
      }
   }
}
