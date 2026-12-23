package com.tryken.trydeas_meleez.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
   public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "trydeas_meleez");
   public static final DeferredHolder<MobEffect, BleedingEffect> BLEEDING = MOB_EFFECTS.register("bleeding", BleedingEffect::new);

   public static void register(IEventBus eventBus) {
      MOB_EFFECTS.register(eventBus);
   }
}
