package dev.fieldmed;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.fml.ModList;

public final class Temperature {
   static final int UNITS = 6000;
   static final int MIN = 180000;
   static final int NORMAL = 216000;
   boolean enabled = true;
   int units = 216000;
   int secondsClock;
   int damageClock;
   int nauseaClock;
   int faintClock;
   int faint;
   private Climate climate = Climate.MILD;
   private int netRate;
   private int coldClock;
   private MobEffectInstance coldDarkness;
   private MobEffectInstance weakness;
   private MobEffectInstance nausea;

   public static Temperature.Stage stage(int var0) {
      if (var0 < 3200) {
         return Temperature.Stage.HYPOTHERMIA;
      } else if (var0 < 3500) {
         return Temperature.Stage.COLD;
      } else if (var0 < 3800) {
         return Temperature.Stage.NORMAL;
      } else {
         return var0 < 4100 ? Temperature.Stage.HOT : Temperature.Stage.HYPERTHERMIA;
      }
   }

   void resetForHealing(ServerPlayer player) {
      if (enabled) { toggle(player); toggle(player); }
      units=NORMAL; secondsClock=damageClock=nauseaClock=faintClock=faint=coldClock=netRate=0;
   }

   void toggle(ServerPlayer var1) {
      this.enabled = !this.enabled;
      if (!this.enabled) {
         this.coldClock = this.netRate = 0;
         if (this.coldDarkness != null && var1.getEffect(MobEffects.DARKNESS) == this.coldDarkness && this.stateCanClearDarkness(var1)) {
            var1.removeEffect(MobEffects.DARKNESS);
         }

         this.coldDarkness = null;
         this.faint = this.damageClock = this.nauseaClock = this.faintClock = this.secondsClock = 0;
         this.clearWeakness(var1);
         if (this.nausea != null && var1.getEffect(MobEffects.CONFUSION) == this.nausea) {
            var1.removeEffect(MobEffects.CONFUSION);
         }

         this.nausea = null;
      }
   }

   private boolean stateCanClearDarkness(ServerPlayer var1) {
      HealthState var2 = FieldMedicine.state(var1);
      return var2.faintTicks() == 0 && var2.air > 0 && !var2.injuryEffects.containsKey(MobEffects.DARKNESS);
   }

   boolean extreme() {
      return this.enabled && (this.units < 192000 || this.units >= 246000);
   }

   private void tickCold(ServerPlayer var1, Temperature.Stage var2) {
      if (var2 != Temperature.Stage.COLD && var2 != Temperature.Stage.HYPOTHERMIA) {
         this.coldClock = 0;
      } else if (++this.coldClock >= 600) {
         this.coldClock = 0;
         int var3 = var2 == Temperature.Stage.HYPOTHERMIA ? 100 : 40;
         MobEffectInstance var4 = var1.getEffect(MobEffects.DARKNESS);
         var1.addEffect(new MobEffectInstance(MobEffects.DARKNESS, var3, 0, true, false, true));
         if (var4 == null) {
            this.coldDarkness = var1.getEffect(MobEffects.DARKNESS);
         }
      }
   }

   private void clearWeakness(ServerPlayer var1) {
      if (this.weakness != null && var1.getEffect(MobEffects.WEAKNESS) == this.weakness) {
         var1.removeEffect(MobEffects.WEAKNESS);
      }

      this.weakness = null;
   }

   void tick(ServerPlayer var1, HealthState var2) {
      if (this.enabled) {
         if (this.faint > 0) {
            this.faint--;
         }

         Temperature.Stage var3 = stage(this.units / 60);
         this.tickCold(var1, var3);
         if (!this.extreme()) {
            this.damageClock = 0;
         } else if (++this.damageClock >= 300) {
            this.damageClock = 0;

            for (BodyPart var4 : BodyPart.ALL) {
               if (var2.visible(var4)) {
                  FieldMedicine.drainPart(var1, var2, var4);
               }
            }
         }

         if (var3 != Temperature.Stage.HYPERTHERMIA) {
            this.faintClock = 0;
         } else if (++this.faintClock >= 1200) {
            this.faintClock = 0;
            this.faint = 200;
         }

         if (var3 != Temperature.Stage.HOT && var3 != Temperature.Stage.HYPERTHERMIA) {
            this.nauseaClock = 0;
            if (this.weakness != null) {
               this.clearWeakness(var1);
            }
         } else {
            int var13 = var3 == Temperature.Stage.HOT ? 0 : 1;
            MobEffectInstance var15 = var1.getEffect(MobEffects.WEAKNESS);
            if (var15 == this.weakness && var15 != null && var15.getAmplifier() != var13) {
               this.clearWeakness(var1);
               var15 = null;
            }

            if (var15 == null || var15 == this.weakness && var15.getDuration() <= 10) {
               var1.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, var13, true, false, true));
               this.weakness = var1.getEffect(MobEffects.WEAKNESS);
            }

            if (++this.nauseaClock >= 600) {
               this.nauseaClock = 0;
               if (var13 == 1 || var1.getRandom().nextFloat() < 0.25F) {
                  MobEffectInstance var17 = var1.getEffect(MobEffects.CONFUSION);
                  var1.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, true, false, true));
                  if (var17 == null) {
                     this.nausea = var1.getEffect(MobEffects.CONFUSION);
                  }
               }
            }
         }

         if (++this.secondsClock >= 20) {
            this.secondsClock = 0;
            ThermalRules var14 = ThermalRules.get(var1);
            ServerLevel var16 = var1.serverLevel();
            Holder var18 = var16.getBiome(var1.blockPosition());
            this.climate = Climate.classify(var18);
            int var19 = var14.rate(var18, this.climate);
            int var8 = var16.isRainingAt(var1.blockPosition().above()) ? -10 : 0;
            int var9 = ModList.get().isLoaded("curios") ? ThermalBelt.tickSecond(var1, var14) : 0;
            Exposure var10 = Exposure.sample(var1, var14);
            boolean var11 = var9 > 0 && this.units < 216000 || var9 < 0 && this.units > 216000;
            if (this.climate == Climate.MILD
               && var19 == 0
               && var8 == 0
               && var10.heat == 0
               && var10.cold == 0
               && (var10.limitedHeat == 0 || this.units >= 216000)
               && !var11) {
               var19 = Math.clamp((long)(216000 - this.units), -25, 25);
            }

            int var12 = var10.apply(this.units, var19 + var8, var9);
            this.netRate = var12 - this.units;
            this.units = var12;
         }
      }
   }

   void snapshot(CompoundTag var1) {
      var1.putBoolean("thermal", this.enabled);
      var1.putInt("degrees", this.units / 60);
      var1.putString("climate", this.climate.name());
      var1.putInt("netRate", this.netRate);
      if (this.enabled && this.units < 210000) {
         float var2 = this.units < 192000 ? 1.15F : 0.3F;
         var1.putFloat("shake", var1.getFloat("shake") + var2);
      }
   }

   CompoundTag save() {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("enabled", this.enabled);
      var1.putInt("units", this.units);
      var1.putInt("secondsClock", this.secondsClock);
      var1.putInt("coldClock", this.coldClock);
      var1.putInt("damageClock", this.damageClock);
      var1.putInt("nauseaClock", this.nauseaClock);
      var1.putInt("faintClock", this.faintClock);
      var1.putInt("faint", this.faint);
      return var1;
   }

   void load(CompoundTag var1) {
      if (var1.contains("units")) {
         this.enabled = var1.getBoolean("enabled");
         this.units = Math.clamp((long)var1.getInt("units"), 180000, 252000);
         this.secondsClock = Math.clamp((long)var1.getInt("secondsClock"), 0, 19);
         this.coldClock = Math.clamp((long)var1.getInt("coldClock"), 0, 599);
         this.damageClock = Math.clamp((long)var1.getInt("damageClock"), 0, 299);
         this.nauseaClock = Math.clamp((long)var1.getInt("nauseaClock"), 0, 599);
         this.faintClock = Math.clamp((long)var1.getInt("faintClock"), 0, 1199);
         this.faint = Math.clamp((long)var1.getInt("faint"), 0, 200);
      }
   }

   public static enum Stage {
      HYPOTHERMIA(-12352001),
      COLD(-8922113),
      NORMAL(-1),
      HOT(-23998),
      HYPERTHERMIA(-47032);

      public final int color;

      private Stage(int var3) {
         this.color = var3;
      }
   }
}
