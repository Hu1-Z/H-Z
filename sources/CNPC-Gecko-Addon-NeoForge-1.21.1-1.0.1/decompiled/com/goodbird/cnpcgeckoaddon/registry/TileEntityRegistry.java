package com.goodbird.cnpcgeckoaddon.registry;

import com.goodbird.cnpcgeckoaddon.tile.TileEntityCustomModel;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD, modid = "cnpcgeckoaddon")
public class TileEntityRegistry {
   public static BlockEntityType<? extends TileEntityCustomModel> tileEntityCustomModel;

   @SubscribeEvent
   public static void registerBlocks(RegisterEvent event) {
      if (event.getRegistry() == BuiltInRegistries.BLOCK_ENTITY_TYPE) {
         tileEntityCustomModel = createTile("custommodeltileentity", TileEntityCustomModel::new);
         Registry.register(event.getRegistry(), "cnpcgeckoaddon:custommodeltileentity", tileEntityCustomModel);
      }
   }

   private static <T extends BlockEntity> BlockEntityType<T> createTile(String key, BlockEntitySupplier<T> factoryIn, Block... blocks) {
      Builder<T> builder = Builder.of(factoryIn, blocks);
      return builder.build(Util.fetchChoiceType(References.BLOCK_ENTITY, key));
   }
}
