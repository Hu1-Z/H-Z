package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.advancement.criteria.OttoSprintTrigger
import com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger
import com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger
import java.util.function.Supplier
import net.minecraft.advancements.CriterionTrigger
import net.minecraft.core.registries.Registries
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModCriteriaTriggers {
   public final val REGISTRY: DeferredRegister<CriterionTrigger<*>>

   @JvmField
   @NotNull
   public final val RPG_MELEE_EXPLOSION: Supplier<RPGMeleeExplosionTrigger>

   @JvmField
   @NotNull
   public final val OTTO_SPRINT: Supplier<OttoSprintTrigger>

   @JvmField
   @NotNull
   public final val VEHICLE_HURT: Supplier<VehicleHurtTrigger>

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(Registries.TRIGGER_TYPE, "superbwarfare")
      REGISTRY = var10000
      val var0: DeferredHolder = REGISTRY.register("rpg_melee_explosion", com/atsuishio/superbwarfare/init/ModCriteriaTriggers##Lambda_0_65())
      RPG_MELEE_EXPLOSION = var0 as Supplier<RPGMeleeExplosionTrigger>
      val var1: DeferredHolder = REGISTRY.register("otto_sprint", com/atsuishio/superbwarfare/init/ModCriteriaTriggers##Lambda_1_65())
      OTTO_SPRINT = var1 as Supplier<OttoSprintTrigger>
      val var2: DeferredHolder = REGISTRY.register("vehicle_hurt", com/atsuishio/superbwarfare/init/ModCriteriaTriggers##Lambda_2_65())
      VEHICLE_HURT = var2 as Supplier<VehicleHurtTrigger>
   }
}
