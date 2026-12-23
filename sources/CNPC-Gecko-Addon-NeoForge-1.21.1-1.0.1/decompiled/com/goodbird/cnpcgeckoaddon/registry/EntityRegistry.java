package com.goodbird.cnpcgeckoaddon.registry;

import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD, modid = "cnpcgeckoaddon")
public class EntityRegistry {
   public static EntityType<? extends EntityCustomModel> entityCustomModel;

   @SubscribeEvent
   public static void registerEntities(RegisterEvent event) {
      if (event.getRegistry() == BuiltInRegistries.ENTITY_TYPE) {
         entityCustomModel = registerNewentity(
            event.getRegistry(), EntityCustomModel.class, "custommodelentity", EntityCustomModel::new, 64, 10, false, 0.7F, 2.0F
         );
      }
   }

   private static <T extends Entity> EntityType<T> registerNewentity(
      Registry<EntityType<?>> registry, Class<T> c, String name, EntityFactory<T> factoryIn, int range, int update, boolean velocity, float width, float height
   ) {
      Builder<T> builder = Builder.of(factoryIn, MobCategory.MISC);
      builder.setTrackingRange(range);
      builder.setUpdateInterval(update);
      builder.setShouldReceiveVelocityUpdates(velocity);
      builder.sized(width, height);
      builder.clientTrackingRange(4);
      ResourceLocation registryName = ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", name);
      EntityType<T> entityType = builder.build(registryName.toString());
      Registry.register(registry, registryName, entityType);
      return entityType;
   }

   @SubscribeEvent
   public static void attribute(EntityAttributeCreationEvent event) {
      event.put(entityCustomModel, LivingEntity.createLivingAttributes().add(Attributes.FOLLOW_RANGE).build());
   }
}
