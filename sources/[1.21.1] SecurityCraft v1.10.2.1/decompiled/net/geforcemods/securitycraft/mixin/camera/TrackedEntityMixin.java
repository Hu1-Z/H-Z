package net.geforcemods.securitycraft.mixin.camera;

import com.llamalad7.mixinextras.sugar.Local;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ChunkMap.TrackedEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;

@Mixin(value = TrackedEntity.class, priority = 1100)
public abstract class TrackedEntityMixin {
   @Shadow
   @Final
   Entity entity;

   @ModifyVariable(method = "updatePlayer", name = "flag", at = @At(value = "JUMP", opcode = 153, shift = Shift.BEFORE, ordinal = 2))
   private boolean securitycraft$modifyFlag(boolean original, ServerPlayer player, @Local(ordinal = 0) double viewDistance) {
      if (original) {
         return true;
      }

      Entity camera = player.getCamera();
      if (!BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.getBlockEntitiesAround(player.level(), this.entity.blockPosition(), (int)viewDistance).isEmpty()) {
         return true;
      }

      if (PlayerUtils.isPlayerMountedOnCamera(player)) {
         if (this.entity == player.camera) {
            return true;
         }

         Vec3 relativePosToCamera = camera.position().subtract(this.entity.position());
         return relativePosToCamera.x >= -viewDistance
            && relativePosToCamera.x <= viewDistance
            && relativePosToCamera.z >= -viewDistance
            && relativePosToCamera.z <= viewDistance;
      } else {
         return false;
      }
   }
}
