package com.tacz.guns.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.advancements.critereon.MinMaxBounds.Doubles;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.server.level.ServerPlayer;

public class TargetHitTrigger extends SimpleCriterionTrigger<TargetHitTrigger.TriggerInstance> {
   public static final TargetHitTrigger INSTANCE = new TargetHitTrigger();

   public Codec<TargetHitTrigger.TriggerInstance> codec() {
      return TargetHitTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer player, double distance) {
      this.trigger(player, instance -> instance.distance().matches(distance));
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Doubles distance) implements SimpleInstance {
      public static final Codec<TargetHitTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TargetHitTrigger.TriggerInstance::player),
               Doubles.CODEC.optionalFieldOf("distance", Doubles.ANY).forGetter(TargetHitTrigger.TriggerInstance::distance)
            )
            .apply(instance, TargetHitTrigger.TriggerInstance::new)
      );
   }
}
