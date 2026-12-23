package com.tacz.guns.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class GunRefitTrigger extends SimpleCriterionTrigger<GunRefitTrigger.TriggerInstance> {
   public static final GunRefitTrigger INSTANCE = new GunRefitTrigger();

   public Codec<GunRefitTrigger.TriggerInstance> codec() {
      return GunRefitTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer player, ItemStack before, ItemStack after) {
      if (!ItemStack.matches(before, after)) {
         this.trigger(player, instance -> true);
      }
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleInstance {
      public static final Codec<GunRefitTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(GunRefitTrigger.TriggerInstance::player))
            .apply(instance, GunRefitTrigger.TriggerInstance::new)
      );
   }
}
