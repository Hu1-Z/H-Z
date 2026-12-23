package dev.fieldmed;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class HealthConfig {
   private static final Builder B = new Builder();
   static final DoubleValue BULLET_CHANCE = B.comment("Chance to record a limb injury after a damaging TacZ hit.")
      .defineInRange("taczInjuryChance", 1.0, 0.0, 1.0);
   static final DoubleValue OTHER_CHANCE = B.defineInRange("otherInjuryChance", 1.0, 0.0, 1.0);
   static final IntValue STARVE_STEP = B.defineInRange("starvationIntervalTicks", 200, 1, 72000);
   static final DoubleValue LIMB_FOOD_FACTOR = B.defineInRange("limbRecoveryExhaustionMultiplier", 1.25, 1.0, 10.0);
   static final DoubleValue LIMB_FACTOR = B.defineInRange("limbDamageMultiplier", 1.0, 0.01, 20.0);
   static final DoubleValue HEALTH_FACTOR = B.comment("Fraction of regular damage that also reduces vanilla hearts. Armor and absorption still apply.")
      .defineInRange("vanillaDamageMultiplier", 0.25, 0.01, 1.0);
   static final DoubleValue GREY_PENALTY = B.comment("Maximum vanilla health lost per disabled body part, in HP. Two HP are one heart.")
      .defineInRange("disabledMaxHealthLoss", 2.0, 0.0, 20.0);
   static final IntValue MIN_FOOD = B.defineInRange("minimumFoodForFieldRecovery", 1, 1, 20);
   static final IntValue LIMB_REGEN_TICKS = B.defineInRange("limbRecoveryIntervalTicks", 1200, 1, 72000);
   static final DoubleValue LIMB_REGEN_HP = B.defineInRange("minorInjuryRecoveryHp", 1.0, 0.01, 24.0);
   static final BooleanValue DIRECT_FOOD = B.comment("Списывать еду с видимой шкалы за движение и восстановление. false = сначала тратить насыщение.")
      .define("directFood", true);
   static final DoubleValue FOOD_COST = B.comment("Сколько истощения нужно на половину значка еды при directFood = true.")
      .defineInRange("exhaustionPerFood", 4.0, 0.1, 100.0);
   static final DoubleValue SPRINT_COST = B.comment("Истощение за метр спринта.").defineInRange("sprintPerMeter", 0.1, 0.0, 20.0);
   static final DoubleValue SWIM_COST = B.comment("Истощение за метр в воде.").defineInRange("swimPerMeter", 0.01, 0.0, 20.0);
   static final DoubleValue JUMP_COST = B.comment("Истощение за обычный прыжок.").defineInRange("jump", 0.05, 0.0, 20.0);
   static final DoubleValue SPRINT_JUMP_COST = B.comment("Истощение за прыжок на бегу.").defineInRange("sprintJump", 0.2, 0.0, 20.0);
   static final IntValue VEIN_LOSS = B.defineInRange("veinBonus", 0, 0, 3000);
   static final IntValue LOSS_STEP = B.defineInRange("lossIntervalTicks", 200, 1, 72000);
   static final IntValue LOSS_I = B.defineInRange("bloodLossLevel1", 100, 0, 3000);
   static final IntValue LOSS_II = B.defineInRange("bloodLossLevel2", 200, 0, 3000);
   static final IntValue LOSS_III = B.defineInRange("bloodLossLevel3", 300, 0, 3000);
   static final IntValue DRIP_STEP = B.defineInRange("decalIntervalTicks", 25, 5, 72000);
   static final IntValue BLOOD_REGEN_TICKS = B.defineInRange("bloodRegenIntervalTicks", 1200, 1, 72000);
   static final IntValue BLOOD_REGEN = B.defineInRange("bloodRegenAmount", 100, 0, 3000);
   static final DoubleValue FOOD_FACTOR = B.defineInRange("bloodRecoveryExhaustionMultiplier", 1.5, 1.0, 10.0);
   static final DoubleValue FAINT_CHANCE = B.defineInRange("criticalBloodFaintChance", 0.5, 0.0, 1.0);
   static final IntValue FAINT_STEP = B.defineInRange("criticalBloodCheckIntervalTicks", 1200, 20, 72000);
   static final IntValue FAINT_DURATION = B.defineInRange("faintDurationTicks", 100, 1, 72000);
   static final DoubleValue DROP_CHANCE = B.defineInRange("disabledHandDropChance", 0.25, 0.0, 1.0);
   static final IntValue DROP_STEP = B.defineInRange("disabledHandCheckIntervalTicks", 1200, 1, 72000);
   static final DoubleValue ARM_SHAKE = B.defineInRange("aimShakeDegreesPerInjuredArm", 1.05, 0.0, 12.0);
   static final DoubleValue HEAD_CHANCE = B.defineInRange("headSymptomChance", 0.2, 0.0, 1.0);
   static final IntValue HEAD_STEP = B.defineInRange("headSymptomCheckIntervalTicks", 300, 1, 72000);
   static final IntValue HEAD_DURATION = B.defineInRange("headSymptomDurationTicks", 100, 1, 72000);
   static final IntValue OXYGEN_STEP = B.defineInRange("emptyLungsLimbDamageIntervalTicks", 600, 1, 72000);
   static final IntValue CHEST_DARKNESS = B.defineInRange("emptyLungsDarknessTicks", 60, 1, 72000);
   static final IntValue LEG_EFFECT = B.defineInRange("legSlownessTicks", 30, 2, 72000);
   static final IntValue PAINKILLER = B.defineInRange("targetedMedicineDurationTicks", 1200, 1, 72000);
   static final ModConfigSpec SPEC = B.build();

   static {
      B.push("injuries");
      B.pop();
      B.push("hunger");
      B.pop();
      B.push("blood");
      B.pop();
      B.push("effects");
      B.pop();
   }

   private HealthConfig() {
   }
}
