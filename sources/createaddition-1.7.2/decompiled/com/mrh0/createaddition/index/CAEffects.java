package com.mrh0.createaddition.index;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.effect.ShockingEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CAEffects {
   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "createaddition");
   public static final DeferredHolder<MobEffect, MobEffect> SHOCKING = EFFECTS.register(
      "shocking",
      () -> new ShockingEffect().addAttributeModifier(Attributes.MOVEMENT_SPEED, CreateAddition.asResource("shocking"), -100.0, Operation.ADD_MULTIPLIED_TOTAL)
   );

   public static void register(IEventBus bus) {
      EFFECTS.register(bus);
   }
}
