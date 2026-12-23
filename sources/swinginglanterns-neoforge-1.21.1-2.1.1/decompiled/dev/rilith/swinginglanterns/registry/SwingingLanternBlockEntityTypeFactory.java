package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class SwingingLanternBlockEntityTypeFactory {
   private static SwingingLanternBlockEntityTypeFactory.Factory factory;

   private SwingingLanternBlockEntityTypeFactory() {
   }

   public static void set(SwingingLanternBlockEntityTypeFactory.Factory factory) {
      SwingingLanternBlockEntityTypeFactory.factory = Objects.requireNonNull(factory, "factory");
   }

   static BlockEntityType<SwingingLanternBlockEntity> register(ResourceLocation id, Block[] blocks) {
      if (factory == null) {
         throw new IllegalStateException("Swinging Lantern block entity type factory was not configured");
      } else {
         return factory.register(id, blocks);
      }
   }

   @FunctionalInterface
   public interface Factory {
      BlockEntityType<SwingingLanternBlockEntity> register(ResourceLocation var1, Block[] var2);
   }
}
