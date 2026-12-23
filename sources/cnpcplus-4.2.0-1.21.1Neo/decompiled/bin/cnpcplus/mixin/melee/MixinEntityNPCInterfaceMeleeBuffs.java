package bin.cnpcplus.mixin.melee;

import bin.cnpcplus.melee.MeleeBuff;
import bin.cnpcplus.melee.MeleeBuffUtil;
import bin.cnpcplus.melee.MeleeBuffsAccess;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceMeleeBuffs {
   @Inject(method = "doHurtTarget", at = @At("RETURN"), require = 1)
   private void cnpcplus$applyBuffs(Entity target, CallbackInfoReturnable<Boolean> cir) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (self.level() != null && !self.level().isClientSide) {
         if (target != null) {
            if (self.stats != null && self.stats.melee != null) {
               List<MeleeBuff> buffs = ((MeleeBuffsAccess)self.stats.melee).cnpcplus$getMeleeBuffs();
               if (buffs != null && !buffs.isEmpty()) {
                  int vanillaType = self.stats.melee.getEffectType();
                  String vanillaName = vanillaType == 0 ? null : MeleeBuffUtil.nameOfNumeric(vanillaType);
                  boolean skipDuplicate = vanillaName != null;

                  for (MeleeBuff buff : buffs) {
                     if (buff != null && buff.effectId != null) {
                        if (skipDuplicate
                           && buff.effectId.equals(vanillaName)
                           && buff.amp == self.stats.melee.getEffectStrength()
                           && buff.seconds == self.stats.melee.getEffectTime()) {
                           skipDuplicate = false;
                        } else if ("cnpcplus:fire".equals(buff.effectId)) {
                           target.setRemainingFireTicks(buff.seconds * 20);
                        } else if (target instanceof LivingEntity living) {
                           Holder<MobEffect> holder = MeleeBuffUtil.holderOf(buff.effectId);
                           if (holder != null) {
                              living.addEffect(new MobEffectInstance(holder, buff.seconds * 20, buff.amp));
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
