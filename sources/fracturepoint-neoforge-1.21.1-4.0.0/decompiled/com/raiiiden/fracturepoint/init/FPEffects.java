package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.effect.CureEffect;
import com.raiiiden.fracturepoint.effect.PropitalEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FPEffects {
   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "fracturepoint");
   public static final DeferredHolder<MobEffect, MobEffect> PROPITAL = EFFECTS.register("propital", PropitalEffect::new);
   public static final DeferredHolder<MobEffect, MobEffect> CURE = EFFECTS.register("cure", CureEffect::new);

   private FPEffects() {
   }
}
