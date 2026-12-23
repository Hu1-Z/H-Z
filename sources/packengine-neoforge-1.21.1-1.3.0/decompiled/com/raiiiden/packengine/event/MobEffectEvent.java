package com.raiiiden.packengine.event;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record MobEffectEvent(
   ResourceLocation effect, int duration, int amplifier, boolean ambient, boolean showParticles, boolean showIcon, MobEffectEvent.Mode mode
) implements UseAction {
   private static final Set<ResourceLocation> REPORTED_MISSING = ConcurrentHashMap.newKeySet();

   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      Holder<MobEffect> resolved = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(this.effect).orElse(null);
      if (resolved == null) {
         if (REPORTED_MISSING.add(this.effect)) {
            System.err.println("[PackEngine] Unknown mob effect '" + this.effect + "' in a use event; skipping it.");
         }
      } else if (((MobEffect)resolved.value()).isInstantenous()) {
         ((MobEffect)resolved.value()).applyInstantenousEffect(user, user, target, this.amplifier, 1.0);
      } else {
         MobEffectInstance current = target.getEffect(resolved);
         int appliedDuration = this.duration;
         int appliedAmplifier = this.amplifier;
         if (current != null) {
            switch (this.mode) {
               case VANILLA:
               default:
                  break;
               case REPLACE:
                  target.removeEffect(resolved);
                  break;
               case EXTEND:
                  appliedDuration += current.getDuration();
                  target.removeEffect(resolved);
                  break;
               case MAX:
                  appliedDuration = Math.max(this.duration, current.getDuration());
                  appliedAmplifier = Math.max(this.amplifier, current.getAmplifier());
                  target.removeEffect(resolved);
            }
         }

         target.addEffect(new MobEffectInstance(resolved, appliedDuration, appliedAmplifier, this.ambient, this.showParticles, this.showIcon), user);
      }
   }

   public enum Mode {
      VANILLA,
      REPLACE,
      EXTEND,
      MAX;
   }
}
