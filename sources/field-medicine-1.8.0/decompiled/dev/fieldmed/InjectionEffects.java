package dev.fieldmed;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre;

final class InjectionEffects {
   private static final ResourceLocation CURE = ResourceLocation.parse("fracturepoint:cure");
   private static final ResourceLocation PROPITAL = ResourceLocation.parse("fracturepoint:propital");

   static void beforeTick(Pre var0) {
      Player var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (var1.isAlive()) {
            HealthState var3 = FieldMedicine.state(var1);
            boolean var4 = false;

            for (MobEffectInstance var5 : var1.getActiveEffects()) {
               ResourceLocation var7 = var5.getEffect().getKey().location();
               if (var7.equals(CURE)) {
                  var4 = true;
               }

               if (var7.equals(PROPITAL) && var5.getDuration() % 100 == 1) {
                  BodyPart[] var11 = BodyPart.ALL;
                  int var10 = BodyPart.ALL.length;

                  for (int var9 = 0; var9 < var10; var9++) {
                     BodyPart var8 = var11[var9];
                     float var12 = var3.hp[var8.ordinal()];
                     if (var3.visible(var8) && var12 > 0.0F && var12 < var8.max) {
                        var3.setHp(var8, var12 + 1.0F);
                     }
                  }
               }
            }

            if (var3.cure == var4) {
               return;
            }

            var3.cure = var4;
            if (var4) {
               var3.faint = 0;
               HealthEffects.clearInjuryEffect(var1, var3, MobEffects.MOVEMENT_SLOWDOWN);
               HealthEffects.clearInjuryEffect(var1, var3, MobEffects.CONFUSION);
               HealthEffects.clearInjuryEffect(var1, var3, MobEffects.DARKNESS);
            }

            HealthEffects.updateMaxHealth(var1, var3);
            HealthNetwork.sync(var1, false);
            return;
         }
      }
   }
}
