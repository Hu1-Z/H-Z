package bincnpc.gun.mixin;

import bincnpc.gun.throwing.CollisionSnapshot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 1100)
public abstract class NpcLongRangeSightMixin {
   @Inject(method = "hasLineOfSight", at = @At("HEAD"), cancellable = true)
   private void cnpcgun$sight(Entity target, CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof EntityNPCInterface npc && npc.level() instanceof ServerLevel level) {
         if (!level.getServer().isSameThread()) {
            cir.setReturnValue(false);
         } else if (target.level() != level) {
            cir.setReturnValue(false);
         } else {
            Vec3 from = npc.getEyePosition();
            Vec3 to = target.getEyePosition();
            if (!(from.distanceToSqr(to) <= 16384.0)) {
               if (npc.distanceToSqr(target) > 4194304.0) {
                  cir.setReturnValue(false);
               } else {
                  cir.setReturnValue(CollisionSnapshot.clear(level, npc, from, to));
               }
            }
         }
      }
   }
}
