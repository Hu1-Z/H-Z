package dev.imb11.fog.client.util.math;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record DarknessCalculation(float fogStart, float fogEnd, float darknessValue) {
   @Contract("_, _, _, _ -> new")
   @NotNull
   public static DarknessCalculation of(@NotNull Minecraft client, float fogStart, float fogEnd, float deltaTick) {
      float renderDistance = client.gameRenderer.getRenderDistance() * 16.0F;
      Entity entity = client.getCameraEntity();
      float darknessValue = 0.0F;
      if (entity instanceof LivingEntity livingEntity) {
         if (livingEntity.hasEffect(MobEffects.BLINDNESS)) {
            fogStart = 64.0F / renderDistance;
            fogEnd = 128.0F / renderDistance;
            darknessValue = 1.0F;
         } else if (livingEntity.hasEffect(MobEffects.DARKNESS)) {
            MobEffectInstance effect = livingEntity.getEffect(MobEffects.DARKNESS);
            if (effect != null) {
               float factor = ((Double)client.options.darknessEffectScale().get()).floatValue();
               float intensity = effect.getBlendFactor(livingEntity, deltaTick) * factor;
               float darknessScale = calculateDarknessScale(livingEntity, deltaTick);
               fogStart = 128.0F / renderDistance * (1.0F - darknessScale);
               fogEnd = 240.0F / renderDistance;
               darknessValue = intensity;
            }
         }

         return new DarknessCalculation(fogStart, fogEnd, darknessValue);
      } else {
         return new DarknessCalculation(fogStart, fogEnd, darknessValue);
      }
   }

   private static float calculateDarknessScale(@NotNull LivingEntity entity, float deltaTick) {
      float darknessFactor = entity.getEffect(MobEffects.DARKNESS).getBlendFactor(entity, deltaTick);
      float factor = 0.45F * darknessFactor;
      return Math.max(0.0F, Mth.cos((entity.tickCount - deltaTick) * (float) Math.PI * 0.025F) * factor);
   }
}
