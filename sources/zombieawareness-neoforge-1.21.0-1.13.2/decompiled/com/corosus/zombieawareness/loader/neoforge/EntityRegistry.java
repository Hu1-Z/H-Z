package com.corosus.zombieawareness.loader.neoforge;

import com.corosus.zombieawareness.EntityScent;
import com.corosus.zombieawareness.ZombieAwareness;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("zombieawareness")
public class EntityRegistry {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, "zombieawareness");
   public static final DeferredHolder<EntityType<?>, EntityType<EntityScent>> SCENT = ENTITY_TYPES.register(
      "scent",
      () -> {
         ZombieAwareness.SENSE = Builder.of(EntityScent::new, MobCategory.MISC)
            .setShouldReceiveVelocityUpdates(false)
            .setUpdateInterval(20)
            .setTrackingRange(128)
            .sized(0.0F, 0.0F)
            .build(ResourceLocation.fromNamespaceAndPath("zombieawareness", "scent").toString());
         return ZombieAwareness.SENSE;
      }
   );

   public static void init(ModContainer container) {
      ENTITY_TYPES.register(container.getEventBus());
   }
}
