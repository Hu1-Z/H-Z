package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.entity.BrassCubeREntity;
import net.mcreator.createstuffadditions.entity.BrassDroneEntity;
import net.mcreator.createstuffadditions.entity.DrillModuleEntity;
import net.mcreator.createstuffadditions.entity.FanModuleEntity;
import net.mcreator.createstuffadditions.entity.FlamethrowerPr2Entity;
import net.mcreator.createstuffadditions.entity.FlamethrowerPrEntity;
import net.mcreator.createstuffadditions.entity.LiftedBlockEntity;
import net.mcreator.createstuffadditions.entity.MagnetModuleEntity;
import net.mcreator.createstuffadditions.entity.VaultModuleEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus = Bus.MOD)
public class CreateSaModEntities {
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "create_sa");
   public static final DeferredHolder<EntityType<?>, EntityType<BrassDroneEntity>> BRASS_DRONE = register(
      "brass_drone",
      Builder.of(BrassDroneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.8F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DrillModuleEntity>> DRILL_MODULE = register(
      "drill_module",
      Builder.of(DrillModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.9F, 0.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MagnetModuleEntity>> MAGNET_MODULE = register(
      "magnet_module",
      Builder.of(MagnetModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.9F, 0.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FanModuleEntity>> FAN_MODULE = register(
      "fan_module",
      Builder.of(FanModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.9F, 0.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VaultModuleEntity>> VAULT_MODULE = register(
      "vault_module",
      Builder.of(VaultModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.9F, 0.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BrassCubeREntity>> BRASS_CUBE_R = register(
      "brass_cube_r",
      Builder.of(BrassCubeREntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(1.0F, 1.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FlamethrowerPrEntity>> FLAMETHROWER_PR = register(
      "flamethrower_pr",
      Builder.of(FlamethrowerPrEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FlamethrowerPr2Entity>> FLAMETHROWER_PR_2 = register(
      "flamethrower_pr_2",
      Builder.of(FlamethrowerPr2Entity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LiftedBlockEntity>> LIFTED_BLOCK = register(
      "lifted_block",
      Builder.of(LiftedBlockEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.9F, 0.9F)
   );

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, Builder<T> entityTypeBuilder) {
      return REGISTRY.register(registryname, () -> entityTypeBuilder.build(registryname));
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerEntity(ItemHandler.ENTITY, (EntityType)DRILL_MODULE.get(), (living, context) -> living.getCombinedInventory());
      event.registerEntity(ItemHandler.ENTITY, (EntityType)MAGNET_MODULE.get(), (living, context) -> living.getCombinedInventory());
      event.registerEntity(ItemHandler.ENTITY, (EntityType)FAN_MODULE.get(), (living, context) -> living.getCombinedInventory());
      event.registerEntity(ItemHandler.ENTITY, (EntityType)VAULT_MODULE.get(), (living, context) -> living.getCombinedInventory());
   }

   @SubscribeEvent
   public static void init(RegisterSpawnPlacementsEvent event) {
      BrassDroneEntity.init(event);
      DrillModuleEntity.init(event);
      MagnetModuleEntity.init(event);
      FanModuleEntity.init(event);
      VaultModuleEntity.init(event);
      BrassCubeREntity.init(event);
      LiftedBlockEntity.init(event);
   }

   @SubscribeEvent
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      event.put((EntityType)BRASS_DRONE.get(), BrassDroneEntity.createAttributes().build());
      event.put((EntityType)DRILL_MODULE.get(), DrillModuleEntity.createAttributes().build());
      event.put((EntityType)MAGNET_MODULE.get(), MagnetModuleEntity.createAttributes().build());
      event.put((EntityType)FAN_MODULE.get(), FanModuleEntity.createAttributes().build());
      event.put((EntityType)VAULT_MODULE.get(), VaultModuleEntity.createAttributes().build());
      event.put((EntityType)BRASS_CUBE_R.get(), BrassCubeREntity.createAttributes().build());
      event.put((EntityType)LIFTED_BLOCK.get(), LiftedBlockEntity.createAttributes().build());
   }
}
