package com.railwayteam.railways.mixin.conductor_possession;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity", priority = 1200)
public abstract class TrackedEntityMixin {
   @Shadow
   @Final
   Entity entity;
   @Unique
   private boolean shouldBeSent = false;

   @Inject(
      method = "updatePlayer",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/Vec3;x:D", ordinal = 0),
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void railways$securitycraft$onUpdatePlayer(ServerPlayer player, CallbackInfo callback, Vec3 unused, int sectionRange, double viewDistance) {
      if (ConductorPossessionController.isPossessingConductor(player)) {
         Entity camera = player.getCamera();
         if (camera == null) {
            return;
         }

         Vec3 relativePosToCamera = camera.position().subtract(this.entity.position());
         if (relativePosToCamera.x >= -viewDistance
            && relativePosToCamera.x <= viewDistance
            && relativePosToCamera.z >= -viewDistance
            && relativePosToCamera.z <= viewDistance) {
            this.shouldBeSent = true;
         }
      }
   }

   @ModifyVariable(method = "updatePlayer", ordinal = 0, at = @At(value = "JUMP", opcode = 153, shift = Shift.BEFORE, ordinal = 1))
   public boolean railways$securitycraft$modifyFlag(boolean original) {
      boolean shouldBeSent = this.shouldBeSent;
      this.shouldBeSent = false;
      return this.entity instanceof ConductorEntity || original || shouldBeSent;
   }
}
