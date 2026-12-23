package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.config.server.ProjectileConfig;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity;
import frontline.combat.fcp.FcpWorldSettings;
import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FastThrowableProjectile.class)
public abstract class ArtilleryChunkLoadMixin {
   @Unique
   private boolean fcp$artilleryResolved = false;
   @Unique
   private boolean fcp$artillery = false;

   @Unique
   private boolean fcp$isArtilleryRound() {
      if (this.fcp$artilleryResolved) {
         return this.fcp$artillery;
      }

      Object self = this;
      if (!(self instanceof MortarShellEntity) && !(self instanceof HimarsMissileEntity)) {
         Entity owner = ((FastThrowableProjectile)self).getOwner();
         if (owner == null) {
            return false;
         }

         this.fcp$artilleryResolved = true;
         Entity vehicle = owner.getVehicle();
         this.fcp$artillery = vehicle != null && FcpWorldSettings.ARTILLERY.contains(EntityType.getKey(vehicle.getType()).toString());
         return this.fcp$artillery;
      } else {
         this.fcp$artilleryResolved = true;
         return this.fcp$artillery = true;
      }
   }

   @Redirect(
      method = "tick",
      at = @At(value = "INVOKE", remap = false, target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;")
   )
   private Object fcp$artilleryChunkLoading(BooleanValue value) {
      return value == ProjectileConfig.PROJECTILE_CHUNK_LOADING && this.fcp$isArtilleryRound() ? Boolean.TRUE : value.get();
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxBuildHeight()I"))
   private int fcp$artilleryChunkHeight(ServerLevel level) {
      return this.fcp$isArtilleryRound() ? Integer.MAX_VALUE : level.getMaxBuildHeight();
   }
}
