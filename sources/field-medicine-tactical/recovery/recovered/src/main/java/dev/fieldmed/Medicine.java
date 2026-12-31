package dev.fieldmed;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import me.xjqsh.lrtactical.api.event.ConsumableUseEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

final class Medicine {
   private Medicine() {
   }

   static void finished(ConsumableUseEvent var0) {
      LivingEntity var2;
      if ((var2 = var0.getUser()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (var1.isAlive() && "lrtactical".equals(var0.getConsumableId().getNamespace())) {
            HealthState var3;
            Boolean var10000;
            label84: {
               label91: {
                  var3 = FieldMedicine.state(var1);
                  String var5;
                  switch ((var5 = var0.getConsumableId().getPath()).hashCode()) {
                     case -2028533954:
                        if (var5.equals("ibuprofen")) {
                           var3.limbMedicine = (Integer)HealthConfig.PAINKILLER.get();
                           HealthEffects.clearInjuryEffect(var1, var3, MobEffects.MOVEMENT_SLOWDOWN);
                           var10000 = true;
                           break label84;
                        }
                        break label91;
                     case -1367602500:
                        if (var5.equals("carfak")) {
                           var10000 = apply(var3, 2, var1x -> eligibleMedkit(var3, var1x), true);
                           break label84;
                        }
                        break label91;
                     case -1224317007:
                        if (var5.equals("vaseline")) {
                           var10000 = apply(var3, 1, var1x -> eligibleBalm(var3, var1x), true);
                           break label84;
                        }
                        break label91;
                     case -1148845762:
                        if (var5.equals("blood_pack")) {
                           int var8 = var3.blood;
                           var3.blood = Math.min(3000, var3.blood + 1000);
                           var10000 = var3.blood != var8;
                           break label84;
                        }
                        break label91;
                     case -1027322149:
                        if (var5.equals("goldenstar")) {
                           var10000 = apply(var3, 2, var1x -> eligibleBalm(var3, var1x), true);
                           break label84;
                        }
                        break label91;
                     case -897679105:
                        if (!var5.equals("amoxicillin")) {
                           break label91;
                        }
                        break;
                     case -891051833:
                        if (var5.equals("surv12")) {
                           var10000 = apply(var3, 2, var1x -> var3.grade(var1x).severe() || bleedingVein(var3, var1x), false);
                           break label84;
                        }
                        break label91;
                     case 96522:
                        if (var5.equals("ai2")) {
                           var10000 = apply(var3, 1, var1x -> eligibleMedkit(var3, var1x), false);
                           break label84;
                        }
                        break label91;
                     case 98633:
                        if (var5.equals("cms")) {
                           var10000 = apply(var3, 1, var1x -> var3.grade(var1x).severe() || bleedingVein(var3, var1x), false);
                           break label84;
                        }
                        break label91;
                     case 417477903:
                        if (!var5.equals("amoxycillin")) {
                           break label91;
                        }
                        break;
                     default:
                        break label91;
                  }

                  HealthNetwork.stopConcussion(var1);
                  var3.coreMedicine = 1200;
                  var3.limbMedicine = Math.max(var3.limbMedicine, 1200);
                  HealthEffects.clearInjuryEffect(var1, var3, MobEffects.MOVEMENT_SLOWDOWN);
                  HealthEffects.clearInjuryEffect(var1, var3, MobEffects.CONFUSION);
                  if (var3.faintTicks() <= 0) {
                     HealthEffects.clearInjuryEffect(var1, var3, MobEffects.DARKNESS);
                  }

                  for (BodyPart var6 : List.of(BodyPart.HEAD, BodyPart.CHEST)) {
                     if (var3.grade(var6) == BodyPart.Grade.YELLOW) {
                        var3.treat(var6, BodyPart.Grade.GREEN);
                     }
                  }

                  var10000 = true;
                  break label84;
               }

               var10000 = null;
            }

            Boolean var4 = var10000;
            if (var4 == null) {
               return;
            }

            HealthEffects.updateMaxHealth(var1, var3);
            HealthNetwork.sync(var1, false);
            var1.displayClientMessage(Component.translatable(var4 ? "fieldmed.med.applied" : "fieldmed.med.no_target"), true);
            return;
         }
      }
   }

   private static boolean bleedingVein(HealthState var0, BodyPart var1) {
      return var1 == BodyPart.GROIN && var0.veinBleed;
   }

   private static boolean eligibleBalm(HealthState var0, BodyPart var1) {
      return var1 != BodyPart.GROIN && var0.grade(var1) == BodyPart.Grade.YELLOW;
   }

   private static boolean eligibleMedkit(HealthState var0, BodyPart var1) {
      return var0.grade(var1) == BodyPart.Grade.YELLOW
         || var0.grade(var1) == BodyPart.Grade.RED
         || bleedingVein(var0, var1) && var0.grade(var1) != BodyPart.Grade.GREY;
   }

   private static boolean apply(HealthState var0, int var1, Predicate<BodyPart> var2, boolean var3) {
      ArrayList var4 = new ArrayList();

      for (BodyPart var5 : BodyPart.ALL) {
         if ((var0.visible(var5) || var0.grade(var5).severe() || bleedingVein(var0, var5)) && var2.test(var5)) {
            var4.add(var5);
         }
      }

      var4.sort(
         Comparator.<BodyPart>comparingInt(var1x -> var1x.ordinal() == var0.selected ? 0 : 1)
            .thenComparingInt(var1x -> bleedingVein(var0, var1x) ? -1 : 0)
            .thenComparingInt(var1x -> -var0.grade(var1x).ordinal())
            .thenComparingDouble(var1x -> (double)(var0.hp[var1x.ordinal()] / (float)var1x.max))
      );

      for (int var9 = 0; var9 < Math.min(var1, var4.size()); var9++) {
         BodyPart var10 = (BodyPart)var4.get(var9);

         BodyPart.Grade var11 = switch (var0.grade(var10)) {
            case GREEN, YELLOW -> BodyPart.Grade.GREEN;
            case RED -> var3 ? BodyPart.Grade.GREEN : BodyPart.Grade.YELLOW;
            case GREY -> BodyPart.Grade.RED;
         };
         var0.treat(var10, var11);
         if (var10 == BodyPart.GROIN) {
            var0.veinBleed = false;
         }
      }

      return !var4.isEmpty();
   }
}
