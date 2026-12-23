package dev.acoustics.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.TacHitResult;
import dev.acoustics.Flyby;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityKineticBullet.class, remap = false)
abstract class FlightMixin {
   @Shadow
   private int pierce;
   @Shadow
   private boolean explosion;
   @Unique
   private Flyby acoustics$flight;

   @WrapOperation(
      method = "onBulletTick",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tacz/guns/util/block/BlockRayTrace;rayTraceBlocks(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )
   )
   private BlockHitResult acoustics$trace(Level var1, ClipContext var2, Operation<BlockHitResult> var3) {
      if (!Flyby.supported((EntityKineticBullet)this)) {
         return (BlockHitResult)var3.call(new Object[]{var1, var2});
      }

      Boolean var4 = Flyby.TRACING.get();
      Flyby.TRACING.set(true);

      try {
         BlockHitResult var5 = (BlockHitResult)var3.call(new Object[]{var1, var2});
         if (this.acoustics$flight == null) {
            this.acoustics$flight = new Flyby();
         }

         this.acoustics$flight.begin(var2.getFrom(), var5.getLocation());
         return var5;
      } finally {
         if (var4 == null) {
            Flyby.TRACING.remove();
         } else {
            Flyby.TRACING.set(var4);
         }
      }
   }

   @Inject(method = "onHitEntity", at = @At("HEAD"))
   private void acoustics$impact(TacHitResult var1, Vec3 var2, Vec3 var3, CallbackInfo var4) {
      if (this.acoustics$flight != null) {
         this.acoustics$flight.hit(var1.getEntity().getId(), var1.getLocation(), this.pierce <= 1 || this.explosion);
      }
   }

   @Inject(method = "onBulletTick", at = @At("RETURN"))
   private void acoustics$pass(CallbackInfo var1) {
      if (this.acoustics$flight != null) {
         this.acoustics$flight.finish((EntityKineticBullet)this);
      }
   }
}
