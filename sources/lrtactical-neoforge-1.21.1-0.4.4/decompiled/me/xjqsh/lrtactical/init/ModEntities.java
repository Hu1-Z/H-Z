package me.xjqsh.lrtactical.init;

import me.xjqsh.lrtactical.entity.EffectCloudGrenadeEntity;
import me.xjqsh.lrtactical.entity.GrenadeEntity;
import me.xjqsh.lrtactical.entity.SmokeGrenadeEntity;
import me.xjqsh.lrtactical.entity.StickyGrenadeEntity;
import me.xjqsh.lrtactical.entity.StunGrenadeEntity;
import me.xjqsh.lrtactical.entity.sp.SpEffectCloudEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, "lrtactical");
   public static DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> GRENADE = ENTITY_TYPES.register("explode_grenade", () -> GrenadeEntity.TYPE);
   public static DeferredHolder<EntityType<?>, EntityType<StickyGrenadeEntity>> STICKY_GRENADE = ENTITY_TYPES.register(
      "sticky_grenade_entity", () -> StickyGrenadeEntity.TYPE
   );
   public static DeferredHolder<EntityType<?>, EntityType<SmokeGrenadeEntity>> SMOKE_GRENADE = ENTITY_TYPES.register(
      "smoke_grenade", () -> SmokeGrenadeEntity.TYPE
   );
   public static DeferredHolder<EntityType<?>, EntityType<StunGrenadeEntity>> STUN_GRENADE = ENTITY_TYPES.register("stun_grenade", () -> StunGrenadeEntity.TYPE);
   public static DeferredHolder<EntityType<?>, EntityType<EffectCloudGrenadeEntity>> EFFECT_GRENADE = ENTITY_TYPES.register(
      "effect_grenade", () -> EffectCloudGrenadeEntity.TYPE
   );
   public static DeferredHolder<EntityType<?>, EntityType<SpEffectCloudEntity>> EFFECT_CLOUD = ENTITY_TYPES.register(
      "sp_effect_cloud", () -> SpEffectCloudEntity.TYPE
   );
}
