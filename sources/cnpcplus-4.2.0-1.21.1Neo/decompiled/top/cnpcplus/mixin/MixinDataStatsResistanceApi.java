package top.cnpcplus.mixin;

import java.util.Arrays;
import noppes.npcs.Resistances;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.stats.DamageResistanceTable;

@Mixin(value = DataStats.class, remap = false)
public abstract class MixinDataStatsResistanceApi {
   @Shadow
   public Resistances resistances;
   @Shadow
   private EntityNPCInterface npc;

   @Unique
   public String[] getResistanceTypes() {
      return Arrays.stream(DamageResistanceTable.TYPES).map(type -> "minecraft:" + type).toArray(String[]::new);
   }

   @Unique
   public float getResistance(String type) {
      return DamageResistanceTable.get(this.resistances, type);
   }

   @Unique
   public void setResistance(String type, float percent) {
      DamageResistanceTable.set(this.resistances, type, percent);
      this.npc.updateClient = true;
   }

   @Unique
   public float[] getResistances() {
      return (float[])DamageResistanceTable.values(this.resistances).clone();
   }

   @Unique
   public void setResistances(float[] percentages) {
      if (percentages != null && percentages.length == DamageResistanceTable.TYPES.length) {
         for (float value : percentages) {
            DamageResistanceTable.validate(value);
         }

         System.arraycopy(percentages, 0, DamageResistanceTable.values(this.resistances), 0, percentages.length);
         this.npc.updateClient = true;
      } else {
         throw new IllegalArgumentException("Expected " + DamageResistanceTable.TYPES.length + " vanilla resistance values");
      }
   }

   @Unique
   public void setKnockbackResistance(float percent) {
      this.resistances.knockback = 1.0F + DamageResistanceTable.validate(percent) / 100.0F;
      this.npc.updateClient = true;
   }

   @Unique
   public float getKnockbackResistance() {
      return (this.resistances.knockback - 1.0F) * 100.0F;
   }

   @Inject(method = "setResistance(IF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$legacySet(int type, float value, CallbackInfo ci) {
      value = Math.max(0.0F, Math.min(2.0F, value));

      String[] types = switch (type) {
         case 0 -> new String[]{"mob_attack", "mob_attack_no_aggro", "player_attack"};
         case 1 -> new String[]{"arrow", "trident", "mob_projectile", "fireball", "unattributed_fireball", "wither_skull", "thrown", "wind_charge", "spit"};
         case 2 -> new String[]{"explosion", "player_explosion"};
         default -> new String[0];
      };

      for (String id : types) {
         DamageResistanceTable.set(this.resistances, id, (value - 1.0F) * 100.0F);
      }

      if (type == 0) {
         this.resistances.melee = value;
      }

      if (type == 1) {
         this.resistances.arrow = value;
      }

      if (type == 2) {
         this.resistances.explosion = value;
      }

      if (type == 3) {
         this.resistances.knockback = value;
      }

      this.npc.updateClient = true;
      ci.cancel();
   }
}
