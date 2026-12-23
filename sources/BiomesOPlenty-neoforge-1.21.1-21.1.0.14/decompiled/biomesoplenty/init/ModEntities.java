package biomesoplenty.init;

import biomesoplenty.api.entity.BOPEntities;
import biomesoplenty.entity.BoatBOP;
import biomesoplenty.entity.ChestBoatBOP;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public class ModEntities {
   public static void registerEntities(BiConsumer<ResourceLocation, EntityType<?>> func) {
      BOPEntities.BOAT = register(
         func, Builder.of(BoatBOP::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("biomesoplenty:boat"), "boat"
      );
      BOPEntities.CHEST_BOAT = register(
         func, Builder.of(ChestBoatBOP::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("biomesoplenty:chest_boat"), "chest_boat"
      );
   }

   private static EntityType<?> register(BiConsumer<ResourceLocation, EntityType<?>> func, EntityType<?> entityType, String name) {
      func.accept(ResourceLocation.fromNamespaceAndPath("biomesoplenty", name), entityType);
      return entityType;
   }
}
