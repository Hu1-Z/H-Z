package dev.fieldmed;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.util.INBTSerializable;

final class HealthState implements INBTSerializable<CompoundTag> {
   static final int BLOOD_BAND = 1000;
   static final int MAX_BLOOD = 3000;
   static final int MAX_AIR = 3600;
   final float[] hp = new float[BodyPart.ALL.length];
   final Map<Holder<MobEffect>, MobEffectInstance> injuryEffects = new HashMap<>();
   final int[] handTicks = new int[2];
   final Temperature temperature = new Temperature();
   int blood = 3000;
   int air = 3600;
   int oxygenClock;
   int bleedClock;
   int dripClock;
   int bloodClock;
   int limbClock;
   int frostTicks;
   int faintClock;
   int faint;
   int headClock;
   int limbMedicine;
   int coreMedicine;
   boolean cure;
   int starvationClock;
   double foodRemainder;
   boolean expanded;
   boolean veinBleed;
   int selected = -1;
   boolean ownsPronePose;
   CompoundTag lastSent;

   HealthState() {
      BodyPart[] var4 = BodyPart.ALL;
      int var3 = BodyPart.ALL.length;

      for (int var2 = 0; var2 < var3; var2++) {
         BodyPart var1 = var4[var2];
         this.hp[var1.ordinal()] = var1.max;
      }
   }

   BodyPart.Grade grade(BodyPart var1) {
      float var2 = this.hp[var1.ordinal()];
      if (var2 <= 0.0F) {
         return BodyPart.Grade.GREY;
      } else if (var2 < var1.max * 0.45F) {
         return BodyPart.Grade.RED;
      } else {
         return var2 < var1.max * 0.8F ? BodyPart.Grade.YELLOW : BodyPart.Grade.GREEN;
      }
   }

   BodyPart.Grade bloodGrade() {
      if (this.blood <= 0) {
         return BodyPart.Grade.GREY;
      } else if (this.blood <= 1000) {
         return BodyPart.Grade.RED;
      } else {
         return this.blood <= 2000 ? BodyPart.Grade.YELLOW : BodyPart.Grade.GREEN;
      }
   }

   boolean visible(BodyPart var1) {
      return !var1.extra() || this.expanded;
   }

   boolean recoverableLimbs() {
      BodyPart[] var4 = BodyPart.ALL;
      int var3 = BodyPart.ALL.length;

      for (int var2 = 0; var2 < var3; var2++) {
         BodyPart var1 = var4[var2];
         if (this.visible(var1) && this.grade(var1) == BodyPart.Grade.YELLOW) {
            return true;
         }
      }

      return false;
   }

   int bleedLevel() {
      if (!this.veinBleed && this.greyLimbs() <= 0) {
         int var1 = 0;
         BodyPart[] var5 = BodyPart.ALL;
         int var4 = BodyPart.ALL.length;

         for (int var3 = 0; var3 < var4; var3++) {
            BodyPart var2 = var5[var3];
            if (this.grade(var2) == BodyPart.Grade.RED) {
               var1++;
            }
         }

         return Math.min(3, var1);
      } else {
         return 3;
      }
   }

   int injuredArms() {
      int var1 = 0;
      BodyPart[] var5 = BodyPart.ARMS;
      int var4 = BodyPart.ARMS.length;

      for (int var3 = 0; var3 < var4; var3++) {
         BodyPart var2 = var5[var3];
         if (this.grade(var2).severe()) {
            var1++;
         }
      }

      return var1;
   }

   int greyLimbs() {
      int var1 = 0;
      BodyPart[] var5 = BodyPart.ALL;
      int var4 = BodyPart.ALL.length;

      for (int var3 = 0; var3 < var4; var3++) {
         BodyPart var2 = var5[var3];
         if (this.grade(var2) == BodyPart.Grade.GREY) {
            var1++;
         }
      }

      return var1;
   }

   int faintTicks() {
      return Math.max(this.cure ? 0 : this.faint, this.temperature.faint);
   }

   boolean sprintBlocked() {
      return this.cure
         ? this.temperature.faint > 0
         : this.faintTicks() > 0
            || this.coreMedicine <= 0 && this.grade(BodyPart.CHEST) == BodyPart.Grade.GREY
            || this.limbMedicine <= 0 && (this.grade(BodyPart.LEFT_LEG) == BodyPart.Grade.GREY || this.grade(BodyPart.RIGHT_LEG) == BodyPart.Grade.GREY);
   }

   void setHp(BodyPart var1, float var2) {
      this.hp[var1.ordinal()] = Mth.clamp(var2, 0.0F, var1.max);
   }

   void treat(BodyPart var1, BodyPart.Grade var2) {
      float var3 = switch (var2) {
         case GREEN -> var1.max;
         case YELLOW -> var1.max * 0.55F;
         case RED -> var1.max * 0.3F;
         case GREY -> 0.0F;
      };
      this.setHp(var1, var3);
   }

   public CompoundTag serializeNBT(Provider var1) {
      CompoundTag var2 = new CompoundTag();
      BodyPart[] var6 = BodyPart.ALL;
      int var5 = BodyPart.ALL.length;

      for (int var4 = 0; var4 < var5; var4++) {
         BodyPart var3 = var6[var4];
         var2.putFloat(var3.name(), this.hp[var3.ordinal()]);
      }

      var2.putInt("blood", this.blood);
      var2.putInt("air", this.air);
      var2.putInt("lossClock", this.bleedClock);
      var2.putInt("frostTicks", this.frostTicks);
      var2.putInt("faintClock", this.faintClock);
      var2.putInt("faint", this.faint);
      var2.putInt("headClock", this.headClock);
      var2.putInt("format", 4);
      var2.put("temperature", this.temperature.save());
      var2.putInt("oxygenClock", this.oxygenClock);
      var2.putInt("limbMedicine", this.limbMedicine);
      var2.putInt("coreMedicine", this.coreMedicine);
      var2.putInt("bloodClock", this.bloodClock);
      var2.putInt("limbClock", this.limbClock);
      var2.putInt("starvationClock", this.starvationClock);
      var2.putDouble("foodRemainder", this.foodRemainder);
      var2.putIntArray("handTicks", this.handTicks);
      var2.putBoolean("expanded", this.expanded);
      var2.putBoolean("vein", this.veinBleed);
      var2.putInt("target", this.selected);
      return var2;
   }

   public void deserializeNBT(Provider var1, CompoundTag var2) {
      BodyPart[] var6 = BodyPart.ALL;
      int var5 = BodyPart.ALL.length;

      for (int var4 = 0; var4 < var5; var4++) {
         BodyPart var3 = var6[var4];
         if (var2.contains(var3.name())) {
            float var7 = var2.getFloat(var3.name());
            if (var2.getInt("format") < 2) {
               if (var3 == BodyPart.HEAD) {
                  var7 *= 0.5F;
               }

               if (var3 == BodyPart.CHEST) {
                  var7 *= 0.6666667F;
               }
            }

            if (var2.getInt("format") < 4 && var3.extra()) {
               var7 *= var3.max / (var2.getInt("format") < 3 ? 12.0F : 4.0F);
            }

            this.setHp(var3, Float.isFinite(var7) ? var7 : var3.max);
         }
      }

      if (var2.contains("blood")) {
         this.blood = Mth.clamp(var2.getInt("blood"), 0, 3000);
      }

      if (var2.contains("air")) {
         this.air = Mth.clamp(var2.getInt("air"), 0, 3600);
      }

      this.bleedClock = Math.max(0, var2.getInt("lossClock"));
      this.frostTicks = Math.clamp(var2.getInt("frostTicks"), 0, 60);
      this.faintClock = var2.getInt("format") >= 2 ? Math.max(0, var2.getInt("faintClock")) : 0;
      this.faint = Math.max(0, var2.getInt("faint"));
      this.headClock = Math.max(0, var2.getInt("headClock"));
      this.limbMedicine = Math.max(0, var2.getInt("limbMedicine"));
      this.coreMedicine = Math.max(0, var2.getInt("coreMedicine"));
      this.bloodClock = Math.max(0, var2.getInt("bloodClock"));
      this.limbClock = Math.max(0, var2.getInt("limbClock"));
      this.starvationClock = Math.max(0, var2.getInt("starvationClock"));
      double var8 = var2.getDouble("foodRemainder");
      this.foodRemainder = var8 >= 0.0 && var8 < 1.0 ? var8 : 0.0;
      int[] var9 = var2.getIntArray("handTicks");

      for (int var10 = 0; var10 < Math.min(var9.length, this.handTicks.length); var10++) {
         this.handTicks[var10] = Math.max(0, var9[var10]);
      }

      this.oxygenClock = Math.max(0, var2.getInt("oxygenClock"));
      this.temperature.load(var2.getCompound("temperature"));
      this.expanded = var2.getBoolean("expanded");
      this.veinBleed = var2.getBoolean("vein");
      this.selected = var2.contains("target") && BodyPart.byId(var2.getInt("target")) != null ? var2.getInt("target") : -1;
   }

   CompoundTag snapshot() {
      CompoundTag var1 = new CompoundTag();
      var1.putInt("blood", this.blood);
      var1.putBoolean("frost", this.frostTicks > 0);
      var1.putInt("bleed", this.bleedLevel());
      var1.putInt("air", (this.air + 11) / 12);
      var1.putBoolean("faint", this.faintTicks() > 0);
      var1.putBoolean("sprintBlocked", this.sprintBlocked());
      var1.putBoolean("painRelief", this.cure || this.coreMedicine > 0);
      var1.putBoolean("lungs", !this.cure && this.grade(BodyPart.CHEST).severe());
      var1.putBoolean("expanded", this.expanded);
      var1.putBoolean("vein", this.veinBleed);
      var1.putInt("target", this.selected);
      var1.putFloat("shake", !this.cure && this.limbMedicine <= 0 ? (float)(this.injuredArms() * (Double)HealthConfig.ARM_SHAKE.get()) : 0.0F);
      this.temperature.snapshot(var1);
      BodyPart[] var5 = BodyPart.ALL;
      int var4 = BodyPart.ALL.length;

      for (int var3 = 0; var3 < var4; var3++) {
         BodyPart var2 = var5[var3];
         var1.putFloat(var2.name(), Math.round(this.hp[var2.ordinal()] * 10.0F) / 10.0F);
         var1.putByte(var2.name() + "_grade", (byte)this.grade(var2).ordinal());
      }

      return var1;
   }
}
