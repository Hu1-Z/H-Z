package com.mrh0.createaddition.datagen;

import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType.Builder;
import com.simibubi.create.api.registry.CreateRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

public class CAPotatoProjectileTypesDatagen {
   public static void bootstrap(BootstrapContext<PotatoCannonProjectileType> bs) {
      register(
         bs,
         "chocolate_cake",
         new Builder()
            .damage(8)
            .addItems(new ItemLike[]{CABlocks.CHOCOLATE_CAKE.asItem()})
            .knockback(0.1F)
            .reloadTicks(15)
            .renderTumbling()
            .sticky()
            .velocity(1.1F)
            .soundPitch(0.8F)
            .build()
      );
      register(
         bs,
         "honey_cake",
         new Builder()
            .damage(8)
            .addItems(new ItemLike[]{CABlocks.HONEY_CAKE.asItem()})
            .knockback(0.1F)
            .reloadTicks(15)
            .renderTumbling()
            .sticky()
            .velocity(1.0F)
            .soundPitch(0.8F)
            .build()
      );
   }

   private static void register(BootstrapContext<PotatoCannonProjectileType> bs, String name, PotatoCannonProjectileType type) {
      bs.register(ResourceKey.create(CreateRegistries.POTATO_PROJECTILE_TYPE, ResourceLocation.fromNamespaceAndPath("createaddition", name)), type);
   }
}
