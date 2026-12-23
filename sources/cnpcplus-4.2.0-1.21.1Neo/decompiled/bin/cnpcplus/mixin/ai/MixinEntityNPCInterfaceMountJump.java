package bin.cnpcplus.mixin.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.mixin.EntityLivingIMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceMountJump {
   @Unique
   private int cnpcplus$jumpDelay = 0;

   @Inject(method = "travel", at = @At("HEAD"))
   private void cnpcplus$mountJump(Vec3 travelVector, CallbackInfo ci) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (this.cnpcplus$jumpDelay > 0) {
         this.cnpcplus$jumpDelay--;
      }

      if (self.ais != null) {
         if (self.ais.movementType == 0) {
            if (self.ais.mountControl) {
               if (self.isAlive() && self.isVehicle()) {
                  if (self.onGround()) {
                     if (this.cnpcplus$jumpDelay <= 0) {
                        LivingEntity rider = self.getControllingPassenger();
                        if (rider instanceof Player) {
                           if (rider instanceof EntityLivingIMixin access) {
                              if (access.jumping()) {
                                 self.jumpFromGround();
                                 this.cnpcplus$jumpDelay = 10;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
