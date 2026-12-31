package dev.fieldmed;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

final class HealthEffects {
   private static final ResourceLocation LOST_HEALTH = FieldMedicine.id("disabled_limbs");
   private static final AttributeModifier FAINT_SPEED = new AttributeModifier(FieldMedicine.id("faint"), -1.0, Operation.ADD_MULTIPLIED_TOTAL);

   private HealthEffects() {
   }

   static void tick(ServerPlayer var0, HealthState var1) {
      if (var1.limbMedicine > 0) {
         var1.limbMedicine--;
      }

      if (var1.coreMedicine > 0) {
         var1.coreMedicine--;
      }

      if (var1.faint > 0) {
         var1.faint--;
      }

      var1.temperature.tick(var0, var1);
      if (hasFatalInjury(var1)) {
         var0.kill();
      } else {
         updateBlood(var0, var1);
         if (var1.blood == 0) {
            HealthNetwork.sync(var0, false);
            var0.kill();
         } else {
            updateFainting(var0, var1);
            if (var1.sprintBlocked()) {
               var0.setSprinting(false);
            }

            updateChest(var0, var1);
            if (!var1.cure && var1.coreMedicine <= 0) {
               updateHead(var0, var1);
            }

            updateLegs(var0, var1);
            FieldMedicine.tickHands(var0, var1);
            tickNutrition(var0, var1);
         }
      }
   }

   static void creativeHeal(ServerPlayer player, HealthState state) {
      if (!player.isCreative() || !player.isAlive()) return;
      HealingScene.cancel(player);
      for (BodyPart part : BodyPart.ALL) state.setHp(part, part.max);
      state.blood=HealthState.MAX_BLOOD; state.air=HealthState.MAX_AIR;
      state.veinBleed=false; state.frostTicks=0;
      state.oxygenClock=state.bleedClock=state.dripClock=state.bloodClock=state.limbClock=0;
      state.faint=state.faintClock=state.headClock=state.starvationClock=0;
      state.limbMedicine=state.coreMedicine=0;
      java.util.Arrays.fill(state.handTicks,0);
      for (Holder<MobEffect> effect : java.util.List.copyOf(state.injuryEffects.keySet()))
          clearInjuryEffect(player,state,effect);
      state.temperature.resetForHealing(player);
      updateFainting(player,state);
      updateMaxHealth(player,state);
      player.setHealth(player.getMaxHealth());
      HealthNetwork.stopConcussion(player);
      HealthNetwork.sync(player,true);
   }

   static boolean hasFatalInjury(HealthState var0) {
      return var0.blood <= 0 || var0.grade(BodyPart.HEAD) == BodyPart.Grade.GREY;
   }

   static boolean fed(ServerPlayer var0) {
      return var0.getFoodData().getFoodLevel() >= (Integer)HealthConfig.MIN_FOOD.get();
   }

   private static void tickNutrition(ServerPlayer var0, HealthState var1) {
      if (var0.getFoodData().getFoodLevel() == 0) {
         if (++var1.starvationClock >= (Integer)HealthConfig.STARVE_STEP.get()) {
            var1.starvationClock = 0;

            for (BodyPart var2 : BodyPart.ALL) {
               if (var1.visible(var2)) {
                  FieldMedicine.drainPart(var0, var1, var2);
               }
            }

            updateMaxHealth(var0, var1);
         }
      } else {
         var1.starvationClock = 0;
      }

      boolean var9 = var1.recoverableLimbs();
      boolean var10 = var1.bleedLevel() == 0 && var1.blood < 3000;
      if (!var9) {
         var1.limbClock = 0;
      }

      if (!var10) {
         var1.bloodClock = 0;
      }

      if (fed(var0)) {
         float var11 = 0.0F;
         if (var9 && ++var1.limbClock >= (Integer)HealthConfig.LIMB_REGEN_TICKS.get()) {
            var1.limbClock = 0;

            for (BodyPart var12 : BodyPart.ALL) {
               if (var1.visible(var12) && var1.grade(var12) == BodyPart.Grade.YELLOW) {
                  var1.setHp(var12, var1.hp[var12.ordinal()] + ((Double)HealthConfig.LIMB_REGEN_HP.get()).floatValue());
               }
            }

            var11 = ((Double)HealthConfig.LIMB_FOOD_FACTOR.get()).floatValue();
         }

         if (var10 && ++var1.bloodClock >= (Integer)HealthConfig.BLOOD_REGEN_TICKS.get()) {
            var1.bloodClock = 0;
            var1.blood = Math.min(3000, var1.blood + (Integer)HealthConfig.BLOOD_REGEN.get());
            var11 = Math.max(var11, ((Double)HealthConfig.FOOD_FACTOR.get()).floatValue());
         }

         if (var11 > 0.0F) {
            Hunger.charge(var0, (double)var11);
         }
      }
   }

   private static void updateBlood(ServerPlayer var0, HealthState var1) {
      int var2 = var1.bleedLevel();
      if (var2 > 0) {
         var1.bloodClock = 0;
         if (++var1.bleedClock >= (Integer)HealthConfig.LOSS_STEP.get()) {
            var1.bleedClock = 0;

            int var3 = switch (var2) {
               case 1 -> HealthConfig.LOSS_I.get();
               case 2 -> HealthConfig.LOSS_II.get();
               default -> HealthConfig.LOSS_III.get();
            };
            if (var1.veinBleed) {
               var3 += HealthConfig.VEIN_LOSS.get();
            }

            var1.blood = Math.max(0, var1.blood - var3);
         }

         if (var1.dripClock <= 0) {
            HealthNetwork.drip(var0, var2);
            var1.dripClock = (Integer)HealthConfig.DRIP_STEP.get();
         }

         var1.dripClock--;
      } else {
         var1.bleedClock = 0;
         var1.dripClock = 0;
      }
   }

   private static void updateFainting(ServerPlayer var0, HealthState var1) {
      if (var1.cure || var1.bloodGrade() != BodyPart.Grade.RED) {
         var1.faintClock = 0;
      } else if (++var1.faintClock >= (Integer)HealthConfig.FAINT_STEP.get()) {
         var1.faintClock = 0;
         if (var1.faint <= 0 && var0.getRandom().nextDouble() < (Double)HealthConfig.FAINT_CHANCE.get()) {
            var1.faint = (Integer)HealthConfig.FAINT_DURATION.get();
         }
      }

      AttributeInstance var2 = var0.getAttribute(Attributes.MOVEMENT_SPEED);
      if (var1.faintTicks() > 0) {
         if (!var1.ownsPronePose && var0.getForcedPose() == null) {
            var0.setForcedPose(Pose.SWIMMING);
            var0.setPose(Pose.SWIMMING);
            var1.ownsPronePose = true;
         }

         if (var2 != null && !var2.hasModifier(FAINT_SPEED.id())) {
            var2.addTransientModifier(FAINT_SPEED);
         }

         var0.setDeltaMovement(var0.getDeltaMovement().multiply(0.0, 1.0, 0.0));
         symptom(var0, var1, MobEffects.DARKNESS, Math.min(40, var1.faintTicks() + 1), 0);
      } else {
         if (var1.ownsPronePose && var0.getForcedPose() == Pose.SWIMMING) {
            var0.setForcedPose(null);
         }

         var1.ownsPronePose = false;
         if (var2 != null && var2.hasModifier(FAINT_SPEED.id())) {
            var2.removeModifier(FAINT_SPEED.id());
         }
      }
   }

   private static void updateChest(ServerPlayer var0, HealthState var1) {
      BodyPart.Grade var2 = var1.grade(BodyPart.CHEST);
      if (!var1.cure) {
         if (!var2.severe()) {
            var1.oxygenClock = 0;
            var1.air = Math.min(3600, var1.air + 48);
         } else {
            int var3 = var2 == BodyPart.Grade.GREY ? 15 : (var0.isSprinting() ? 12 : 4);
            var1.air = Math.max(0, var1.air - var3);
            if (var1.air > 0) {
               var1.oxygenClock = 0;
            } else {
               if (var1.coreMedicine <= 0) {
                  symptom(var0, var1, MobEffects.DARKNESS, (Integer)HealthConfig.CHEST_DARKNESS.get(), 0);
               }

               if (++var1.oxygenClock >= (Integer)HealthConfig.OXYGEN_STEP.get()) {
                  var1.oxygenClock = 0;

                  for (BodyPart var4 : BodyPart.ALL) {
                     if (var1.visible(var4)) {
                        FieldMedicine.drainPart(var0, var1, var4);
                     }
                  }
               }
            }
         }
      }
   }

   private static void updateHead(ServerPlayer var0, HealthState var1) {
      if (var1.grade(BodyPart.HEAD) != BodyPart.Grade.RED) {
         var1.headClock = 0;
      } else if (var1.headClock > 0) {
         var1.headClock--;
      } else {
         var1.headClock = (Integer)HealthConfig.HEAD_STEP.get() - 1;
         if (var0.getRandom().nextDouble() < (Double)HealthConfig.HEAD_CHANCE.get()) {
            int var2 = (Integer)HealthConfig.HEAD_DURATION.get();
            symptom(var0, var1, MobEffects.DARKNESS, var2, 0);
            symptom(var0, var1, MobEffects.CONFUSION, var2, 0);
         }
      }
   }

   private static void updateLegs(ServerPlayer var0, HealthState var1) {
      int var2 = 0;
      if (!var1.cure && var1.limbMedicine <= 0) {
         for (BodyPart var3 : BodyPart.LEGS) {
            BodyPart.Grade var7 = var1.grade(var3);
            if (var7 == BodyPart.Grade.GREY) {
               var2 = 2;
               break;
            }

            if (var7 == BodyPart.Grade.RED) {
               var2++;
            }
         }
      }

      if (var2 > 0) {
         symptom(var0, var1, MobEffects.MOVEMENT_SLOWDOWN, (Integer)HealthConfig.LEG_EFFECT.get(), var2 - 1);
      } else if (var1.temperature.extreme()) {
         symptom(var0, var1, MobEffects.MOVEMENT_SLOWDOWN, 22, 0);
      }
   }

   private static void symptom(ServerPlayer var0, HealthState var1, Holder<MobEffect> var2, int var3, int var4) {
      MobEffectInstance var5 = var0.getEffect(var2);
      MobEffectInstance var6 = var1.injuryEffects.get(var2);
      if (var5 == null || var5 == var6 && (var5.getDuration() < var3 - 1 || var5.getAmplifier() != var4)) {
         if (var5 != null && var5.getAmplifier() > var4) {
            var0.removeEffect(var2);
         }

         var0.addEffect(new MobEffectInstance(var2, var3, var4, true, false, false));
         MobEffectInstance var7 = var0.getEffect(var2);
         if (var7 != null) {
            var1.injuryEffects.put(var2, var7);
         }
      }
   }

   static void clearInjuryEffect(ServerPlayer var0, HealthState var1, Holder<MobEffect> var2) {
      MobEffectInstance var3 = var1.injuryEffects.remove(var2);
      if (var3 != null && var0.getEffect(var2) == var3) {
         var0.removeEffect(var2);
      }
   }

   static void updateMaxHealth(ServerPlayer var0, HealthState var1) {
      AttributeInstance var2 = var0.getAttribute(Attributes.MAX_HEALTH);
      if (var2 != null) {
         AttributeModifier var3 = var2.getModifier(LOST_HEALTH);
         double var4 = var1.cure ? 0.0 : (double)(-var1.greyLimbs()) * (Double)HealthConfig.GREY_PENALTY.get();
         if (var3 == null || var3.amount() != var4) {
            if (var3 != null) {
               var2.removeModifier(LOST_HEALTH);
            }

            if (var4 < 0.0) {
               var2.addTransientModifier(new AttributeModifier(LOST_HEALTH, var4, Operation.ADD_VALUE));
            }

            if (var0.getHealth() > var0.getMaxHealth()) {
               var0.setHealth(var0.getMaxHealth());
            }
         }
      }
   }
}
