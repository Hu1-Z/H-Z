package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.balance.VehicleArmor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VehicleEntity.class)
public abstract class VehicleArmorMixin {
   @Inject(method = "hurt", at = @At("HEAD"))
   private void fcp$forgetAbsentDriver(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      VehicleEntity self = (VehicleEntity)this;
      Entity attacker = source.getEntity();
      if (attacker != null && attacker == self.getLastDriver() && attacker.getVehicle() != self) {
         self.setLastDriverUUID("undefined");
      }
   }

   @Redirect(
      method = "hurt",
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/damage/DamageModifier;compute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"
      )
   )
   private float fcp$squadDamage(DamageModifier modifier, Entity entity, DamageSource source, float amount) {
      float sbw = modifier.compute(entity, source, amount);
      return VehicleArmor.damage((VehicleEntity)this, source, amount, sbw);
   }
}
