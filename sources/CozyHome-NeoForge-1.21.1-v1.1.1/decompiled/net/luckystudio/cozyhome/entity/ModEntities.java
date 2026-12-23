package net.luckystudio.cozyhome.entity;

import java.util.ArrayList;
import java.util.List;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModEntities {
   private static final List<ModRegistries.Entry<EntityType<?>>> ENTITY_TYPES = new ArrayList<>();
   public static final EntityType<SeatEntity> SEAT_ENTITY = register(
      "seat", Builder.of(SeatEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build(CozyHome.id("seat").toString())
   );

   private static <T extends EntityType<?>> T register(String name, T entityType) {
      ENTITY_TYPES.add(new ModRegistries.Entry<>(name, entityType));
      return entityType;
   }

   public static void onRegister(RegisterEvent event) {
      ModRegistries.registerAll(event, Registries.ENTITY_TYPE, ENTITY_TYPES);
   }

   public static void registerModEntities() {
      CozyHome.LOGGER.info("Registering entities for cozyhome");
   }
}
