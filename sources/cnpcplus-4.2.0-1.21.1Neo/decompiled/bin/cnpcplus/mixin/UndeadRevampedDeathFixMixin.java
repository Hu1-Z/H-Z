package bin.cnpcplus.mixin;

import java.lang.reflect.Method;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch", remap = false)
public abstract class UndeadRevampedDeathFixMixin {
   @Unique
   private int cnpcplus$savedDeathTime;

   @Unique
   private static Object cnpcplus$getOriginal(Object patch) {
      try {
         for (Class<?> c = patch.getClass(); c != null; c = c.getSuperclass()) {
            try {
               Method m = c.getDeclaredMethod("getOriginal");
               m.setAccessible(true);
               return m.invoke(patch);
            } catch (NoSuchMethodException var3) {
            }
         }
      } catch (Exception var4) {
      }

      return null;
   }

   @Unique
   private static boolean cnpcplus$isUndeadRevamped(LivingEntity entity) {
      return entity.getClass().getName().startsWith("net.mcreator.undeadrevamp");
   }

   @Inject(method = "onDeath", at = @At("TAIL"), remap = false)
   private void cnpcplus$initDeathTime(DamageSource damageSource, CallbackInfo ci) {
      if (cnpcplus$getOriginal(this) instanceof LivingEntity living && cnpcplus$isUndeadRevamped(living) && living.deathTime == 0) {
         living.deathTime = 1;
      }
   }

   @Inject(method = "preTick", at = @At("HEAD"), remap = false)
   private void cnpcplus$saveDeathTime(CallbackInfo ci) {
      if (cnpcplus$getOriginal(this) instanceof LivingEntity living && cnpcplus$isUndeadRevamped(living)) {
         this.cnpcplus$savedDeathTime = living.deathTime;
      }
   }

   @Inject(method = "preTick", at = @At("TAIL"), remap = false)
   private void cnpcplus$restoreDeathTime(CallbackInfo ci) {
      if (cnpcplus$getOriginal(this) instanceof LivingEntity living && cnpcplus$isUndeadRevamped(living)) {
         living.deathTime = this.cnpcplus$savedDeathTime;
      }
   }
}
