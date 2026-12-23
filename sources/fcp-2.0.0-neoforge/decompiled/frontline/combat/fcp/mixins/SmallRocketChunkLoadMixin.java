package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FastThrowableProjectile.class, remap = false)
public abstract class SmallRocketChunkLoadMixin {
   @Unique
   private static final Set<String> FCP_CHUNK_LOADING_LAUNCHERS = Set.of("fcp:toyota_hilux_rocket_pod");
   @Unique
   private boolean fcp$forceChunk = false;
   @Unique
   private boolean fcp$resolved = false;

   @Inject(method = "forceLoadChunk", at = @At("HEAD"), cancellable = true, remap = false)
   private void fcp$forceLoadChunk(CallbackInfoReturnable<Boolean> cir) {
      if (!this.fcp$resolved) {
         if (!(this instanceof SmallRocketEntity rocket)) {
            this.fcp$resolved = true;
            return;
         }

         Entity owner = rocket.getOwner();
         if (owner == null) {
            return;
         }

         this.fcp$resolved = true;
         Entity launcher = owner.getVehicle();
         if (launcher != null) {
            String id = EntityType.getKey(launcher.getType()).toString();
            this.fcp$forceChunk = FCP_CHUNK_LOADING_LAUNCHERS.contains(id);
         }
      }

      if (this.fcp$forceChunk) {
         cir.setReturnValue(true);
      }
   }
}
